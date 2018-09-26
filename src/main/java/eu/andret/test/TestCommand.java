package eu.andret.test;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class TestCommand implements CommandExecutor {
	private Test plugin;

	public TestCommand(Test plugin) {
		this.plugin = plugin;
	}

	@Override
	public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
		if (command.getName().equalsIgnoreCase("test")) {
			if (sender instanceof Player) {
				Player player = (Player) sender;
				if (player.hasPermission("test.commands.test")) {
					if (args.length == 3) {
						try {
							double x = Double.parseDouble(args[0]);
							double y = Double.parseDouble(args[1]);
							double z = Double.parseDouble(args[2]);
							World w = player.getWorld();
							Location location = new Location(w, x, y, z);
							player.teleport(location);
							player.sendMessage("You've been teleported to " + x + ", " + y + ", " + z + "!");
						} catch (NumberFormatException e) {
							player.sendMessage("Hey!" + ChatColor.RED + " You gave me non-number argument F..k you!");
						}
					} else {
						sender.sendMessage("Too few args, usage: /test x y z");
					}
				} else {
					sender.sendMessage("Hey! You're breaking the law!");
				}
			} else {
				sender.sendMessage("I'm so sorry console, but this command is only for player.");
			}
		}
		return true;
	}
}
