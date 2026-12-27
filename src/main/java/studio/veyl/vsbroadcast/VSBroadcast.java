package studio.veyl.vsbroadcast;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;
public final class VSBroadcast extends JavaPlugin {
    @Override public void onEnable() {
        saveDefaultConfig();
        BroadcastCommand executor = new BroadcastCommand(this);
        PluginCommand command = getCommand("broadcast");
        if (command == null) { getLogger().severe("Missing broadcast command in plugin.yml."); getServer().getPluginManager().disablePlugin(this); return; }
        command.setExecutor(executor);
        command.setTabCompleter(executor);
        getLogger().info("VSBroadcast 1.0.0 enabled.");
    }
    public void reloadSettings() { reloadConfig(); }
}