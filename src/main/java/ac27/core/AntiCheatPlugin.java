package ac27.core;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.event.PacketListenerCommon;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import java.util.stream.Collectors;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.plugin.java.JavaPlugin;

/** Entry point that Paper loads. Connects packets, checks and staff alerts. */
public final class AntiCheatPlugin extends JavaPlugin implements Listener {

    static final String ALERT_PERMISSION = "27ac.alerts";

    private record Tracked(PlayerSession session, AlertThrottle throttle) {
    }

    /** Read by network threads. */
    private final Map<UUID, PacketInbox> inboxes = new ConcurrentHashMap<>();
    /** Main thread only. */
    private final Map<UUID, Tracked> players = new HashMap<>();
    private List<CheckType> checks = List.of();
    private PacketListenerCommon packetListener;
    private long lastRunMillis;

    @Override
    public void onEnable() {
        try {
            checks = CheckFinder.find(getFile().toPath(), getClassLoader());
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read the checks in the plugin jar", e);
        }
        var packetEvents = PacketEvents.getAPI();
        packetListener = packetEvents.getEventManager().registerListener(new PacketTranslator(inboxes::get));
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getOnlinePlayers().forEach(this::track);
        getServer().getScheduler().runTaskTimer(this, this::runChecks, 1, 1);
        getLogger().info("27AC " + getPluginMeta().getVersion()
                + " enabled (Minecraft " + packetEvents.getServerManager().getVersion().getReleaseName()
                + ", PacketEvents " + packetEvents.getVersion() + ")");
        getLogger().info("Checks (" + checks.size() + "): " + checks.stream()
                .map(check -> check.name() + " by " + check.author())
                .collect(Collectors.joining(", ")));
    }

    @Override
    public void onDisable() {
        if (packetListener != null) {
            PacketEvents.getAPI().getEventManager().unregisterListener(packetListener);
        }
        inboxes.clear();
        players.clear();
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onJoin(PlayerJoinEvent event) {
        track(event.getPlayer());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        inboxes.remove(event.getPlayer().getUniqueId());
        players.remove(event.getPlayer().getUniqueId());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onTeleport(PlayerTeleportEvent event) {
        teleported(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onRespawn(PlayerRespawnEvent event) {
        teleported(event.getPlayer());
    }

    private void track(Player player) {
        var at = player.getLocation();
        players.put(player.getUniqueId(), new Tracked(
                new PlayerSession(checks, (check, error) -> logCrash(player, check, error)), new AlertThrottle()));
        inboxes.put(player.getUniqueId(), new PacketInbox(new Position(at.getX(), at.getY(), at.getZ())));
    }

    private void teleported(Player player) {
        var tracked = players.get(player.getUniqueId());
        if (tracked != null) {
            tracked.session().teleported();
        }
    }

    private void runChecks() {
        long now = System.nanoTime() / 1_000_000;
        boolean serverLagged = lastRunMillis != 0 && now - lastRunMillis > PlayerSession.LAG_MILLIS;
        lastRunMillis = now;

        for (Player player : getServer().getOnlinePlayers()) {
            var tracked = players.get(player.getUniqueId());
            var inbox = inboxes.get(player.getUniqueId());
            if (tracked == null || inbox == null) {
                continue;
            }
            if (serverLagged) {
                tracked.session().serverLagged();
            }
            for (PlayerEvent event = inbox.poll(); event != null; event = inbox.poll()) {
                var results = switch (event) {
                    case ClientTick tick ->
                            tracked.session().onTick(tick, WorldReader.snapshot(player, tick.position()));
                    case Knockback knockback -> tracked.session().onKnockback(knockback);
                };
                for (var result : results) {
                    if (tracked.throttle().allow(result.check().name(), Bukkit.getCurrentTick())) {
                        alert(player, result);
                    }
                }
            }
        }
    }

    private void logCrash(Player player, CheckType check, RuntimeException error) {
        getLogger().log(Level.SEVERE, "Check " + check.name() + " crashed and is off for "
                + player.getName() + " until they rejoin", error);
    }

    /** Tells staff and the console. Never punishes the player. */
    private void alert(Player player, PlayerSession.Result result) {
        String score = String.format(Locale.ROOT, "%.1f", result.flag().score());
        var message = Component.text()
                .append(Component.text("[27AC] ", NamedTextColor.RED))
                .append(Component.text(player.getName(), NamedTextColor.WHITE))
                .append(Component.text(" flagged for ", NamedTextColor.GRAY))
                .append(Component.text(result.check().name(), NamedTextColor.YELLOW))
                .append(Component.text(": " + result.flag().reason() + " (score " + score + ")", NamedTextColor.GRAY))
                .build();
        getServer().getConsoleSender().sendMessage(message);
        for (Player staff : getServer().getOnlinePlayers()) {
            if (staff.hasPermission(ALERT_PERMISSION)) {
                staff.sendMessage(message);
            }
        }
    }
}
