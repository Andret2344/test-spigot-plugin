package eu.andret.test;

import eu.andret.test.player.LocalPlayer;
import eu.andret.test.player.PlayerManager;
import org.bukkit.Material;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;

import java.io.File;
import java.io.IOException;

public class TestListener implements Listener {
	private Test plugin;

	public TestListener(Test plugin) {
		this.plugin = plugin;
		plugin.getServer().getPluginManager().registerEvents(this, plugin);
	}

	@EventHandler
	public void entityDeath(EntityDeathEvent event) {
		LivingEntity entity = event.getEntity();
		Player player = entity.getKiller();
		EntityType type = entity.getType();
		switch (type) {
			case CREEPER:
				healPlayer(player, 2);
				break;
			case SKELETON:
				healPlayer(player, 3);
				break;
			default:
				break;
		}
		entity.getLocation().getBlock().setType(Material.DIAMOND_ORE);
		player.getInventory().addItem(new ItemStack(Material.EMERALD, 3));
	}

	@EventHandler
	public void attack(EntityDamageByEntityEvent e) {
		Entity victim = e.getEntity();
		Entity damager = e.getDamager();
		if (victim instanceof Player && damager instanceof Player) {
			Player player = (Player) victim;
			ItemStack in = player.getInventory().getChestplate();
			ItemStack is = plugin.getItemStack();
			if (in.getItemMeta().getDisplayName().equals(is.getItemMeta().getDisplayName()) &&
					in.getItemMeta().getLore().equals(is.getItemMeta().getLore()) &&
					in.getType().equals(is.getType())) {
				double damage = e.getDamage() / 2;
				e.setCancelled(true);
				healPlayer(player, (int) damage);
			}
		}
	}

	@EventHandler
	public void kill(EntityDeathEvent e) {
		LivingEntity entity = e.getEntity();
		LocalPlayer killer = PlayerManager.getLocalPlayer(entity.getKiller());
		if (entity instanceof Player) {
			LocalPlayer victim = PlayerManager.getLocalPlayer((Player) entity);
			if (killer != null) {
				killer.addKill();
			}
			victim.addDeath();
		} else if (killer != null) {
			killer.addKill();
		}
	}

	public void healPlayer(Player pl, int hp) {
		if (pl.getHealth() + hp > 20) {
			pl.setHealth(20);
		} else {
			pl.setHealth(pl.getHealth() + hp);
		}
	}

	@EventHandler
	public void quit(PlayerQuitEvent event) throws IOException {
		Player player = event.getPlayer();
		LocalPlayer localPlayer = PlayerManager.getLocalPlayer(player);
		YamlConfiguration yamlConfiguration = new YamlConfiguration();
		yamlConfiguration.set("stats.kills", localPlayer.getKills());
		yamlConfiguration.set("stats.broken", localPlayer.getBroken());
		yamlConfiguration.set("stats.crafted", localPlayer.getCrafted());
		yamlConfiguration.set("stats.deaths", localPlayer.getDeaths());
		yamlConfiguration.set("stats.destroyed", localPlayer.getDestroyed());
		yamlConfiguration.set("stats.enchants", localPlayer.getEnchants());
		yamlConfiguration.set("stats.placed", localPlayer.getPlaced());
		File folder = new File(plugin.getDataFolder() + File.separator + "players");
		if (!folder.exists()) {
			folder.mkdir();
		}
		File file = new File(plugin.getDataFolder() + File.separator + "players", player.getUniqueId() + ".yml");
		yamlConfiguration.save(file);
	}

	@EventHandler
	public void join(PlayerJoinEvent event) throws IOException, InvalidConfigurationException {
		Player player = event.getPlayer();
		File file = new File(plugin.getDataFolder() + File.separator + "players", player.getUniqueId() + ".yml");
		if (!file.exists()) {
			return;
		}
		YamlConfiguration yamlConfiguration = new YamlConfiguration();
		yamlConfiguration.load(file);
		new PlayerManager.LocalPlayerBuilder(player)
				.broken(yamlConfiguration.getInt("stat.broken"))
				.crafted(yamlConfiguration.getInt("stat.crafted"))
				.deaths(yamlConfiguration.getInt("stat.deaths"))
				.destroyed(yamlConfiguration.getInt("stat.destroyed"))
				.enchants(yamlConfiguration.getInt("stat.enchants"))
				.kills(yamlConfiguration.getInt("stat.kills"))
				.placed(yamlConfiguration.getInt("stat.placed"))
				.build();
	}
}
