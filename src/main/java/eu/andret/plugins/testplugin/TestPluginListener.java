package eu.andret.plugins.testplugin;

import org.bukkit.Material;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerEggThrowEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.Objects;

public class TestPluginListener implements Listener {
    private final TestPlugin testPlugin;

    public TestPluginListener(final TestPlugin testPlugin) {
        this.testPlugin = testPlugin;
    }

    @EventHandler
    public void entityDeath(EntityDeathEvent event) {
        final LivingEntity entity = event.getEntity();
        final Player player = entity.getKiller();
        if (player == null || !(entity instanceof Monster)) {
            return;
        }
        final EntityType type = entity.getType();
        switch (type) {
            case CREEPER -> healPlayer(player, 2);
            case SKELETON -> healPlayer(player, 3);
        }
        entity.getLocation().getBlock().setType(Material.DIAMOND_ORE);
        player.getInventory().addItem(new ItemStack(Material.EMERALD, 3));
    }

    @EventHandler
    public void kill(final EntityDeathEvent event) {
        final LivingEntity entity = event.getEntity();
        final Player killer = entity.getKiller();
        if (entity instanceof final Player player) {
            testPlugin.getPlayerManager().getStatPlayer(player).addDeath();
        }
        if (killer != null) {
            testPlugin.getPlayerManager().getStatPlayer(killer).addKill();
        }
    }

    @EventHandler
    public void attack(EntityDamageByEntityEvent event) {
        final Entity victim = event.getEntity();
        final Entity entity = event.getDamager();

        if (!(victim instanceof Player player) || !(entity instanceof Player)) {
            return;
        }
        final ItemStack itemStack = player.getInventory().getChestplate();
        if (itemStack == null) {
            return;
        }
        final ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta == null) {
            return;
        }
        final String specialArmor = itemMeta.getPersistentDataContainer().get(testPlugin.getSpecialArmorKey(),
                PersistentDataType.STRING);
        if (!Objects.equals(specialArmor, "healing")) {
            return;
        }
        event.setCancelled(true);
        final double damage = event.getDamage() / 2;
        testPlugin.getServer().getPluginManager().callEvent(new HealingChestplateActivatedEvent(player, (int) damage));
    }

    @EventHandler
    public void heal(final HealingChestplateActivatedEvent event) {
        healPlayer(event.getPlayer(), event.getHealAmount());
    }

    @EventHandler
    public void event(final PlayerEggThrowEvent event) {
        testPlugin.getServer().getScheduler().scheduleSyncDelayedTask(testPlugin, new CurseTask(testPlugin, event.getPlayer()), 60);
    }

    @EventHandler
    public void killChicken(final EntityDeathEvent event) {
        final LivingEntity entity = event.getEntity();
        final Player killer = entity.getKiller();
        if (entity.getType().equals(EntityType.CHICKEN) && killer != null) {
            final int id = testPlugin.getServer().getScheduler().scheduleSyncRepeatingTask(testPlugin,
                    new CurseTask(testPlugin, killer), 40, 20);
            testPlugin.insertScheduler(killer, id);
        }
    }

    private void healPlayer(final Player player, final int hp) {
        final AttributeInstance attribute = player.getAttribute(Attribute.GENERIC_MAX_HEALTH);
        if (attribute != null && attribute.getValue() >= player.getHealth() + hp) {
            player.setHealth(attribute.getValue());
        } else {
            player.setHealth(player.getHealth() + hp);
        }
        player.sendMessage("You have been healed by " + hp + " hp!");
    }
}
