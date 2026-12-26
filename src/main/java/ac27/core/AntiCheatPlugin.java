package ac27.core;

import ac27.examples.FlyCheck;
import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.event.PacketListenerCommon;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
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
    private PacketListenerCommon packetListener;

    @Override
    public void onEnable() {
        var packetEvents = PacketEvents.getAPI();
        packetListener = packetEvents.getEventManager().registerListener(new PacketTranslator(inboxes::get));
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getOnlinePlayers().forEach(this::track);
        getServer().getScheduler().runTaskTimer(this, this::runChecks, 1, 1);
        getLogger().info("27AC " + getPluginMeta().getVersion()
                + " enabled (Minecraft " + packetEvents.getServerManager().getVersion().getReleaseName()
                + ", PacketEvents " + packetEvents.getVersion() + ")");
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
        grace(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onRespawn(PlayerRespawnEvent event) {
        grace(event.getPlayer());
    }

    private void track(Player player) {
        var at = player.getLocation();
        players.put(player.getUniqueId(), new Tracked(new PlayerSession(List.of(new FlyCheck())), new AlertThrottle()));
        inboxes.put(player.getUniqueId(), new PacketInbox(new Position(at.getX(), at.getY(), at.getZ())));
    }

    private void grace(Player player) {
        var tracked = players.get(player.getUniqueId());
        if (tracked != null) {
            tracked.session().grace();
        }
    }

    private void runChecks() {
        for (Player player : getServer().getOnlinePlayers()) {
            var tracked = players.get(player.getUniqueId());
            var inbox = inboxes.get(player.getUniqueId());
            if (tracked == null || inbox == null) {
                continue;
            }
            if (inbox.takeLaunch()) {
                tracked.session().launch();
            }
            String altered = WorldReader.alteredPhysics(player);
            for (ClientTick tick = inbox.poll(); tick != null; tick = inbox.poll()) {
                var surroundings = WorldReader.surroundings(player, tick.position());
                for (var result : tracked.session().handle(tick, surroundings, altered)) {
                    if (tracked.throttle().allow(result.check().name(), Bukkit.getCurrentTick())) {
                        alert(player, result);
                    }
                }
            }
        }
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
