package docs;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

// A stand-in plugin for the PluginGuard docs pictures. Its commands only answer with a line.
public class Dummy extends JavaPlugin {
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        sender.sendMessage("§a[" + getName() + "] /" + command.getName() + " works.");
        return true;
    }
}
