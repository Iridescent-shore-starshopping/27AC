package ac27.core;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Stream;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;

/** {@code /27ac}. The permission is in plugin.yml. */
final class AntiCheatCommand implements TabExecutor {

    private static final DateTimeFormatter DEFAULT_NAME = DateTimeFormatter.ofPattern("yyyy-MM-dd-HHmmss");

    private final AntiCheatPlugin plugin;

    AntiCheatCommand(AntiCheatPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 1 && args[0].equals("reload")) {
            sender.sendMessage(plugin.reload());
            return true;
        }
        if (args.length == 2 && args[0].equals("flags")) {
            Player target = plugin.getServer().getPlayerExact(args[1]);
            if (target == null) {
                sender.sendMessage(args[1] + " is not online.");
            } else {
                plugin.describeFlags(target).forEach(sender::sendMessage);
            }
            return true;
        }
        boolean start = args.length >= 2 && args.length <= 3 && args[0].equals("record") && args[1].equals("start");
        boolean stop = args.length == 2 && args[0].equals("record") && args[1].equals("stop");
        if (!start && !stop) {
            return false;
        }
        // Players can only record themselves, so nobody is recorded without knowing it.
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only a player can do this, because you can only record yourself.");
            return true;
        }
        if (stop) {
            player.sendMessage(plugin.stopRecording(player));
            return true;
        }
        String name = args.length == 3 ? args[2] : LocalDateTime.now().format(DEFAULT_NAME);
        if (!name.matches("[a-z0-9][a-z0-9-]{0,49}")) {
            player.sendMessage("Use only small letters, digits and dashes in the name.");
            return true;
        }
        player.sendMessage(plugin.startRecording(player, name));
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        var options = switch (args.length) {
            case 1 -> Stream.of("flags", "record", "reload");
            case 2 -> switch (args[0]) {
                case "record" -> Stream.of("start", "stop");
                case "flags" -> plugin.getServer().getOnlinePlayers().stream().map(Player::getName);
                default -> Stream.<String>empty();
            };
            default -> Stream.<String>empty();
        };
        return options.filter(option -> option.startsWith(args[args.length - 1])).toList();
    }
}
