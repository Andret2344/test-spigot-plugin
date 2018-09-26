package eu.andret.test;

import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;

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
		Player killer = entity.getKiller();
		if (entity instanceof Player) {
			Player en = (Player) entity;
			if (killer != null) {
				// player kills player
				plugin.addKill(killer.getUniqueId());
				plugin.addDeath(en.getUniqueId());
			} else {
				// entity kills player
				plugin.addDeath(en.getUniqueId());
			}
		} else if (killer != null) {
			// player kills entity
			plugin.addKill(killer.getUniqueId());
		}
	}

	public void healPlayer(Player pl, int hp) {
		if (pl.getHealth() + hp > 20) {
			pl.setHealth(20);
		} else {
			pl.setHealth(pl.getHealth() + hp);
		}
	}
}
