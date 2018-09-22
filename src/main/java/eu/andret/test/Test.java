package eu.andret.test;

import org.bukkit.plugin.java.JavaPlugin;

public final class Test extends JavaPlugin {

	@Override
	public void onEnable() {
		getCommand("test").setExecutor(new TestCommand());
	}

	@Override
	public void onDisable() {
	}
}
