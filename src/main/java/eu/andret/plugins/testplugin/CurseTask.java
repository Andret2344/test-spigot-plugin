package eu.andret.plugins.testplugin;

import org.bukkit.entity.Player;

public class CurseTask implements Runnable {
    private final TestPlugin testPlugin;
    private final Player player;

    public CurseTask(final TestPlugin testPlugin, final Player player) {
        this.testPlugin = testPlugin;
        this.player = player;
    }

    @Override
    public void run() {
        if (player.getHealth() > 2) {
            player.setHealth(player.getHealth() - 2);
        } else {
            player.setHealth(1);
            testPlugin.removeScheduler(player);
        }
        player.sendMessage("Bad!");
    }
}
