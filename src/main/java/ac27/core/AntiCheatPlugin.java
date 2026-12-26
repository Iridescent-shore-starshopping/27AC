package ac27.core;

import com.github.retrooper.packetevents.PacketEvents;
import org.bukkit.plugin.java.JavaPlugin;

/** Entry point that Paper loads. */
public final class AntiCheatPlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        var packetEvents = PacketEvents.getAPI();
        getLogger().info("27AC " + getPluginMeta().getVersion()
                + " enabled (Minecraft " + packetEvents.getServerManager().getVersion().getReleaseName()
                + ", PacketEvents " + packetEvents.getVersion() + ")");
    }
}
