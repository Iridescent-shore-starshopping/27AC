package ac27.core;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.event.PacketListenerCommon;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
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

    /** @param recorder null unless the player is recording */
    private record Tracked(PlayerSession session, AlertThrottle throttle, Recorder recorder) {
    }

    /** Read by network threads. */
    private final Map<UUID, PacketInbox> inboxes = new ConcurrentHashMap<>();
    /** Main thread only. */
    private final Map<UUID, Tracked> players = new HashMap<>();
    private List<CheckType> availableChecks = List.of();
    private Config config;
    private PacketListenerCommon packetListener;
    private long lastRunMillis;

    @Override
    public void onEnable() {
        try {
            availableChecks = CheckFinder.find(getFile().toPath(), getClassLoader());
            config = loadConfig();
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read the plugin jar or config.yml", e);
        }
        var packetEvents = PacketEvents.getAPI();
        packetListener = packetEvents.getEventManager().registerListener(new PacketTranslator(inboxes::get));
        getServer().getPluginManager().registerEvents(this, this);
        Objects.requireNonNull(getCommand("27ac")).setExecutor(new AntiCheatCommand(this));
        getServer().getOnlinePlayers().forEach(this::track);
        getServer().getScheduler().runTaskTimer(this, this::runChecks, 1, 1);
        getLogger().info("27AC " + getPluginMeta().getVersion()
                + " enabled (Minecraft " + packetEvents.getServerManager().getVersion().getReleaseName()
                + ", PacketEvents " + packetEvents.getVersion() + ")");
        getLogger().info(describeChecks());
    }

    @Override
    public void onDisable() {
        if (packetListener != null) {
            PacketEvents.getAPI().getEventManager().unregisterListener(packetListener);
        }
        players.values().forEach(this::saveRecording);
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
        var tracked = players.remove(event.getPlayer().getUniqueId());
        if (tracked != null) {
            saveRecording(tracked);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onTeleport(PlayerTeleportEvent event) {
        teleported(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onRespawn(PlayerRespawnEvent event) {
        teleported(event.getPlayer());
    }

    /** Reads config.yml again. Returns a message for whoever asked. */
    String reload() {
        try {
            config = loadConfig();
        } catch (IOException e) {
            getLogger().log(Level.SEVERE, "Could not read config.yml", e);
            return "Could not read config.yml. The old settings still apply. See the console.";
        }
        players.values().forEach(this::saveRecording);
        getServer().getOnlinePlayers().forEach(player -> startSession(player, null));
        return "Reloaded. " + describeChecks();
    }

    /** Returns a message for the player. */
    String startRecording(Player player, String name) {
        var tracked = players.get(player.getUniqueId());
        if (tracked == null || tracked.recorder() != null) {
            return "You are already recording. Stop with /27ac record stop";
        }
        var file = getDataPath().resolve("recordings").resolve(name + ".jsonl");
        if (Files.exists(file)) {
            return name + " already exists. Pick another name.";
        }
        // A replay starts with fresh checks, so the live run has to as well.
        startSession(player, new Recorder(file));
        return "Recording. Stand still for 3 seconds first, because checks ignore that part.";
    }

    /** Returns a message for the player. */
    String stopRecording(Player player) {
        var tracked = players.get(player.getUniqueId());
        if (tracked == null || tracked.recorder() == null) {
            return "You are not recording.";
        }
        players.put(player.getUniqueId(), new Tracked(tracked.session(), tracked.throttle(), null));
        return saveRecording(tracked);
    }

    private String saveRecording(Tracked tracked) {
        if (tracked.recorder() == null) {
            return "";
        }
        try {
            String summary = tracked.recorder().save();
            getLogger().info(summary);
            return summary;
        } catch (IOException e) {
            getLogger().log(Level.SEVERE, "Could not save a recording", e);
            return "Could not save the recording. See the console.";
        }
    }

    private Config loadConfig() throws IOException {
        return Config.load(getDataPath().resolve("config.yml"), availableChecks, getLogger()::warning);
    }

    private String describeChecks() {
        return "Checks on: " + config.checks().size() + " of " + availableChecks.size() + config.checks().stream()
                .map(check -> check.name() + " by " + check.author())
                .collect(Collectors.joining(", ", " (", ")"));
    }

    private void track(Player player) {
        var at = player.getLocation();
        startSession(player, null);
        inboxes.put(player.getUniqueId(), new PacketInbox(new Position(at.getX(), at.getY(), at.getZ())));
    }

    private void startSession(Player player, Recorder recorder) {
        players.put(player.getUniqueId(), new Tracked(
                new PlayerSession(config.checks(), (check, error) -> logCrash(player, check, error)),
                new AlertThrottle(config.alertIntervalTicks()),
                recorder));
    }

    private void teleported(Player player) {
        var tracked = players.get(player.getUniqueId());
        if (tracked != null) {
            feed(player, tracked, new Step.Teleported());
        }
    }

    /** Runs the checks on one step, records it and alerts staff. */
    private void feed(Player player, Tracked tracked, Step step) {
        var results = tracked.session().handle(step);
        if (tracked.recorder() != null) {
            tracked.recorder().add(step, results);
        }
        for (var result : results) {
            if (tracked.throttle().allow(result.check().name(), Bukkit.getCurrentTick())) {
                alert(player, result);
            }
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
                feed(player, tracked, new Step.ServerLagged());
            }
            for (PlayerEvent event = inbox.poll(); event != null; event = inbox.poll()) {
                feed(player, tracked, switch (event) {
                    case ClientTick tick -> new Step.Tick(tick, WorldReader.snapshot(player, tick.position()));
                    case Knockback knockback -> new Step.Pushed(knockback);
                });
            }
            if (tracked.recorder() != null && tracked.recorder().isFull()) {
                player.sendMessage("The recording reached its limit of 5 minutes. " + stopRecording(player));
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
