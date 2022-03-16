package eu.andret.plugins.testplugin;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.List;

public class TestPluginTabCompleter implements TabCompleter {
    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof final Player player)) {
            return Collections.emptyList();
        }
        if (args.length == 2) {
            return List.of(String.valueOf(player.getLocation().getBlockX()));
        }
        if (args.length == 3) {
            return List.of(String.valueOf(player.getLocation().getBlockY()));
        }
        if (args.length == 4) {
            return List.of(String.valueOf(player.getLocation().getBlockZ()));
        }
        return Collections.emptyList();
    }
}
