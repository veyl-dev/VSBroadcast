package studio.veyl.vsbroadcast;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.command.*;
import java.time.Duration;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
public final class BroadcastCommand implements TabExecutor {
    private final VSBroadcast plugin;
    public BroadcastCommand(VSBroadcast plugin) { this.plugin = plugin; }
    @Override public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String permission = plugin.getConfig().getString("settings.permission", "vsbroadcast.admin");
        if (!sender.hasPermission(permission)) { send(sender, "messages.no-permission"); return true; }
        if (args.length == 0 || args[0].equalsIgnoreCase("help")) { sendHelp(sender); return true; }
        String mode = args[0].toLowerCase(Locale.ROOT);
        if (mode.equals("reload")) { plugin.reloadSettings(); send(sender, "messages.reload"); return true; }
        if (mode.equals("custom")) {
            if (args.length < 3) { send(sender, "messages.usage-custom"); return true; }
            String titleText = join(args, 1, 2);
            String subtitleText = join(args, 2, args.length);
            playSound();
            Title display = Title.title(MessageFormatter.format(titleText), MessageFormatter.format(subtitleText), titleTimes());
            Bukkit.getOnlinePlayers().forEach(player -> player.showTitle(display));
            send(sender, "messages.sent-custom"); return true;
        }
        if (args.length < 2) {
            send(sender, switch (mode) {
                case "actionbar" -> "messages.usage-actionbar";
                case "broadcast" -> "messages.usage-broadcast";
                case "chat" -> "messages.usage-chat";
                case "title" -> "messages.usage-title";
                default -> "messages.unknown";
            }); return true;
        }
        Component message = MessageFormatter.format(join(args, 1, args.length));
        switch (mode) {
            case "actionbar" -> { playSound(); Bukkit.getOnlinePlayers().forEach(p -> p.sendActionBar(message)); send(sender, "messages.sent-actionbar"); }
            case "broadcast" -> {
                playSound();
                Component heading = MessageFormatter.format(plugin.getConfig().getString("settings.default-title", "&#71F5FF&lANNOUNCEMENT"));
                Title display = Title.title(heading, message, titleTimes());
                Bukkit.getOnlinePlayers().forEach(p -> p.showTitle(display));
                send(sender, "messages.sent-broadcast");
            }
            case "chat" -> {
                playSound();
                boolean spacing = plugin.getConfig().getBoolean("settings.chat.blank-lines-around", true);
                if (spacing) Bukkit.broadcast(Component.empty());
                Bukkit.broadcast(prefix().append(Component.space()).append(message));
                if (spacing) Bukkit.broadcast(Component.empty());
                send(sender, "messages.sent-chat");
            }
            case "title" -> {
                playSound();
                Title display = Title.title(message, Component.empty(), titleTimes());
                Bukkit.getOnlinePlayers().forEach(p -> p.showTitle(display));
                send(sender, "messages.sent-title");
            }
            default -> send(sender, "messages.unknown");
        }
        return true;
    }
    private Title.Times titleTimes() {
        long in = Math.max(0, plugin.getConfig().getLong("settings.title.fade-in-ticks", 6));
        long stay = Math.max(0, plugin.getConfig().getLong("settings.title.stay-ticks", 60));
        long out = Math.max(0, plugin.getConfig().getLong("settings.title.fade-out-ticks", 6));
        return Title.Times.times(Duration.ofMillis(in * 50), Duration.ofMillis(stay * 50), Duration.ofMillis(out * 50));
    }
    private void playSound() {
        if (!plugin.getConfig().getBoolean("settings.sound.enabled", true)) return;
        String sound = plugin.getConfig().getString("settings.sound.name", "block.note_block.pling");
        float volume = (float) plugin.getConfig().getDouble("settings.sound.volume", 1.0);
        float pitch = (float) plugin.getConfig().getDouble("settings.sound.pitch", 1.0);
        Bukkit.getOnlinePlayers().forEach(p -> p.playSound(p.getLocation(), sound, volume, pitch));
    }
    private Component prefix() { return MessageFormatter.format(plugin.getConfig().getString("settings.prefix", "&lVSBROADCAST &8|")); }
    private void send(CommandSender sender, String path) {
        String text = plugin.getConfig().getString(path, "&cMissing message: " + path);
        sender.sendMessage(prefix().append(Component.space()).append(MessageFormatter.format(text)));
    }
    private void sendHelp(CommandSender sender) {
        List<String> lines = plugin.getConfig().getStringList("messages.help");
        if (lines.isEmpty()) lines = List.of("&8&m-----------------------------------------", "&b&lVSBROADCAST &8- &e&lCOMMAND HELP", "&e/bc Actionbar <message>", "&e/bc Broadcast <message>", "&e/bc Chat <message>", "&e/bc Title <message>", "&e/bc Custom <title> <subtitle>", "&e/bc reload", "&8&m-----------------------------------------");
        lines.forEach(line -> sender.sendMessage(MessageFormatter.format(line)));
    }
    private static String join(String[] args, int start, int end) { return java.util.Arrays.stream(args, start, end).collect(Collectors.joining(" ")); }
    @Override public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!sender.hasPermission(plugin.getConfig().getString("settings.permission", "vsbroadcast.admin")) || args.length != 1) return List.of();
        List<String> options = List.of("Actionbar", "Broadcast", "Chat", "Title", "Custom", "Help", "reload");
        String prefix = args[0].toLowerCase(Locale.ROOT);
        return options.stream().filter(option -> option.toLowerCase(Locale.ROOT).startsWith(prefix)).toList();
    }
}