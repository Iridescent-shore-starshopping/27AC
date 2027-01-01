package ac27.core;

import java.util.Arrays;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.CommandExecutor;
import org.bukkit.entity.Player;

/** {@code /report}. Any player can use it; only staff see the result. */
final class ReportCommand implements CommandExecutor {

    private final AntiCheatPlugin plugin;

    ReportCommand(AntiCheatPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player reporter)) {
            sender.sendMessage("Only a player can do this.");
            return true;
        }
        if (args.length < 2) {
            sender.sendMessage("Usage: /report <player> <reason>");
            return true;
        }
        String name = args[0];
        if (name.equalsIgnoreCase(reporter.getName())) {
            sender.sendMessage("You cannot report yourself.");
            return true;
        }
        Player target = plugin.getServer().getPlayerExact(name);
        if (target == null) {
            sender.sendMessage(name + " is not online.");
            return true;
        }
        String reason = String.join(" ", Arrays.copyOfRange(args, 1, args.length));
        plugin.reportPlayer(reporter, target, reason);
        reporter.sendMessage("You reported " + target.getName() + ". The staff has been told.");
        return true;
    }
}
