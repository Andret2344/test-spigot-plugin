package eu.andret.plugins.testplugin;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Arrays;

public final class TestPlugin extends JavaPlugin {
    private final NamespacedKey specialArmorKey = new NamespacedKey(this, "special-armor");

    @Override
    public void onEnable() {
        getCommand("test").setExecutor(new TestPluginCommand());
        getServer().getPluginManager().registerEvents(new TestPluginListener(this), this);
        final ItemStack itemStack = createItemStack();
        getServer().addRecipe(createRecipe(itemStack));
    }

    private ShapedRecipe createRecipe(final ItemStack itemStack) {
        final NamespacedKey namespacedKey = new NamespacedKey(this, "diamond-healing-chestplaye");
        final ShapedRecipe shapedRecipe = new ShapedRecipe(namespacedKey, itemStack);
        shapedRecipe.shape("@@@", "@#@", "@@@");
        shapedRecipe.setIngredient('@', Material.GOLD_INGOT);
        shapedRecipe.setIngredient('#', Material.DIAMOND_CHESTPLATE);
        return shapedRecipe;
    }

    private ItemStack createItemStack() {
        final ItemStack itemStack = new ItemStack(Material.DIAMOND_CHESTPLATE);
        final ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta == null) {
            return itemStack;
        }
        itemMeta.setDisplayName(ChatColor.translateAlternateColorCodes('&',
                "&5Healing diamond chestplate"));
        itemMeta.setLore(Arrays.asList("Makes heal", "from damage!"));
        itemMeta.getPersistentDataContainer().set(specialArmorKey, PersistentDataType.STRING, "healing");
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }

    public NamespacedKey getSpecialArmorKey() {
        return specialArmorKey;
    }
}
