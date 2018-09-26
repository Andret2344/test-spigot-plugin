package eu.andret.test;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import java.util.UUID;

public final class Test extends JavaPlugin {
	private ItemStack itemStack;
	private Map<UUID, Integer> deaths = new HashMap<>();
	private Map<UUID, Integer> kills = new HashMap<>();
	private final File deathsFile = new File(getDataFolder(), "deaths.tmp");
	private final File killsFile = new File(getDataFolder(), "kills.tmp");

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
		load(killsFile, kills);
		load(deathsFile, deaths);
	}

	@Override
	public void onDisable() {
		save(killsFile, kills);
		save(deathsFile, deaths);
	}

	public ItemStack getItemStack() {
		return itemStack;
	}

	public int getDeaths(UUID uuid) {
		return deaths.get(uuid);
	}

	public int getKills(UUID uuid) {
		return deaths.get(uuid);
	}

	public void addDeath(UUID uuid) {
		if (!deaths.containsKey(uuid)) {
			deaths.put(uuid, 0);
		}
		deaths.put(uuid, deaths.get(uuid) + 1);
	}

	public void addKill(UUID uuid) {
		if (!kills.containsKey(uuid)) {
			kills.put(uuid, 0);
		}
		kills.put(uuid, kills.get(uuid) + 1);
	}

	private void save(File file, Map<UUID, Integer> map) {
		try {
			if (!file.exists()) {
				file.createNewFile();
			}
			PrintWriter pw = new PrintWriter(new FileWriter(file, true));
			for (Map.Entry<UUID, Integer> entry : map.entrySet()) {
				pw.write(entry.getKey() + ":" + entry.getValue());
			}
			pw.close();
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	private void load(File file, Map<UUID, Integer> map) {
		try {
			if (file.exists()) {
				Scanner scanner = new Scanner(new FileInputStream(file));
				while (scanner.hasNext()) {
					String line = scanner.nextLine();
					UUID uuid = UUID.fromString(line.split(":")[0]);
					int k = Integer.parseInt(line.split(":")[1]);
					map.put(uuid, k);
				}
				scanner.close();
				killsFile.delete();
			}
		} catch (FileNotFoundException e) {
			e.printStackTrace();
		}
	}
}
