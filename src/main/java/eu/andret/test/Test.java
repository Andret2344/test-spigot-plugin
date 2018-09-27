package eu.andret.test;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Arrays;

public final class Test extends JavaPlugin {
	private ItemStack itemStack;

	@Override
	public void onEnable() {
		getCommand("test").setExecutor(new TestCommand(this));
		new TestListener(this);
		saveDefaultConfig();
		itemStack = new ItemStack(Material.DIAMOND_CHESTPLATE);
		ItemMeta im = itemStack.getItemMeta();
		im.setDisplayName(getConfig().getString("chestplate.name").replace("&", "§"));
		im.setLore(Arrays.asList(getConfig().getString("chestplate.lore").replace("&", "§").split("\r")));
		itemStack.setItemMeta(im);
		NamespacedKey namespacedKey = new NamespacedKey(this, getDescription().getName());
		ShapedRecipe shapedRecipe = new ShapedRecipe(namespacedKey, itemStack);
		shapedRecipe.shape("@@@", "@#@", "@@@");
		shapedRecipe.setIngredient('@', Material.GOLD_INGOT);
		shapedRecipe.setIngredient('#', Material.DIAMOND_CHESTPLATE);
		Bukkit.getServer().addRecipe(shapedRecipe);
	}

	public ItemStack getItemStack() {
		return itemStack;
	}
}
