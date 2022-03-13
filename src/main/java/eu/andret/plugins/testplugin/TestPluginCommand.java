package eu.andret.plugins.testplugin;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class TestPluginCommand implements CommandExecutor {
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("I'm so sorry console, but this command is only for players.");
            return true;
        }
        if (args.length != 3) {
            sender.sendMessage("Too few args, usage: /test x y z");
            return true;
        }
        if (!player.hasPermission("test.commands.test")) {
            sender.sendMessage("Insufficient permissions");
            return true;
        }
        try {
            double x = Double.parseDouble(args[0]);
            double y = Double.parseDouble(args[1]);
            double z = Double.parseDouble(args[2]);
            World world = player.getWorld();
            Location location = new Location(world, x, y, z);
            player.teleport(location);
            player.sendMessage("You've been teleported to " + x + ", " + y + ", " + z + "!");
        } catch (NumberFormatException exception) {
            player.sendMessage(ChatColor.RED  + "THis is not a number");
        }
        return true;
    }
}
