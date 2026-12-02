package docs;

import java.util.HashMap;
import java.util.Map;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.permissions.PermissionAttachment;
import org.bukkit.plugin.java.JavaPlugin;

// Console only: "docsperm <player> <permission> true|false|clear". Kept across rejoins, lost on restart.
public class Helper extends JavaPlugin implements Listener {
    private final Map<String, Map<String, Boolean>> perms = new HashMap<>();
    private final Map<String, PermissionAttachment> attached = new HashMap<>();

    @Override
    public void onEnable() { getServer().getPluginManager().registerEvents(this, this); }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (sender instanceof Player || args.length != 3) return false;
        String name = args[0].toLowerCase();
        Map<String, Boolean> m = perms.computeIfAbsent(name, k -> new HashMap<>());
        if (args[2].equals("clear")) m.remove(args[1]); else m.put(args[1], Boolean.parseBoolean(args[2]));
        Player p = Bukkit.getPlayerExact(args[0]);
        if (p != null) apply(p);
        sender.sendMessage("docsperm " + name + " " + m);
        return true;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) { apply(e.getPlayer()); }

    private void apply(Player p) {
        PermissionAttachment old = attached.remove(p.getName().toLowerCase());
        if (old != null) { try { p.removeAttachment(old); } catch (IllegalArgumentException ignored) { } }
        PermissionAttachment a = p.addAttachment(this);
        perms.getOrDefault(p.getName().toLowerCase(), Map.of()).forEach(a::setPermission);
        attached.put(p.getName().toLowerCase(), a);
        p.updateCommands();
    }
}
