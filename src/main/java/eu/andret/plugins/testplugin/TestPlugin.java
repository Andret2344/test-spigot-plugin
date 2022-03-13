package eu.andret.plugins.testplugin;

import org.bukkit.plugin.java.JavaPlugin;

public final class TestPlugin extends JavaPlugin {
    @Override
    public void onEnable() {
        getCommand("test").setExecutor(new TestPluginCommand());
        getServer().getPluginManager().registerEvents(new TestPluginListener(), this);
    }
}
