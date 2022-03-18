package eu.andret.plugins.testplugin;

import eu.andret.plugins.testplugin.player.PlayerManager;
import eu.andret.plugins.testplugin.player.StatPlayer;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONTokener;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class TestPlugin extends JavaPlugin {
    private final NamespacedKey specialArmorKey = new NamespacedKey(this, "special-armor");
    private final Path statsFile = Paths.get(getDataFolder().toString(), "stats.json");
    private final PlayerManager playerManager = new PlayerManager();
    private final Map<Player, Integer> schedulers = new HashMap<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getCommand("test").setExecutor(new TestPluginCommand());
        getCommand("test").setTabCompleter(new TestPluginTabCompleter());
        getServer().getPluginManager().registerEvents(new TestPluginListener(this), this);
        final ItemStack itemStack = createItemStack();
        getServer().addRecipe(createRecipe(itemStack));
        load();
    }

    @Override
    public void onDisable() {
        save();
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
                getConfig().getString("chestplate.name", "Healing chestplate")));
        itemMeta.setLore(translateColorCodes('&', getConfig().getStringList("chestplate.name")));
        itemMeta.getPersistentDataContainer().set(specialArmorKey, PersistentDataType.STRING, "healing");
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }

    public NamespacedKey getSpecialArmorKey() {
        return specialArmorKey;
    }

    private List<String> translateColorCodes(final char altColorChar, final List<String> list) {
        final List<String> result = new ArrayList<>();
        for (final String line : list) {
            result.add(ChatColor.translateAlternateColorCodes(altColorChar, line));
        }
        return result;
    }

    private void load() {
        try {
            if (!Files.exists(statsFile)) {
                return;
            }
            final JSONTokener jsonTokener = new JSONTokener(new FileInputStream(statsFile.toFile()));
            final JSONArray jsonArray = new JSONArray(jsonTokener);
            for (int i = 0; i < jsonArray.length(); i++) {
                final JSONObject jsonObject = jsonArray.getJSONObject(i);
                final UUID uuid = UUID.fromString(jsonObject.getString("uuid"));
                final int kills = jsonObject.getInt("kills");
                final int deaths = jsonObject.getInt("deaths");
                final int enchants = jsonObject.getInt("enchants");
                final int crafted = jsonObject.getInt("crafted");
                final int placed = jsonObject.getInt("placed");
                final int broken = jsonObject.getInt("broken");
                final int destroyed = jsonObject.getInt("destroyed");
                final Player player = getServer().getPlayer(uuid);
                playerManager.insertPlayer(player, kills, deaths, enchants, crafted, placed, broken, destroyed);
            }
            Files.delete(statsFile);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void save() {
        try {
            if (!Files.exists(statsFile)) {
                Files.createFile(statsFile);
            }
            final JSONArray jsonArray = new JSONArray();
            for (final StatPlayer statPlayer : playerManager.getStatPlayers()) {
                final JSONObject jsonObject = new JSONObject();
                jsonObject.put("uuid", statPlayer.getPlayer().getUniqueId());
                jsonObject.put("kills", statPlayer.getKills());
                jsonObject.put("deaths", statPlayer.getDeaths());
                jsonObject.put("enchants", statPlayer.getEnchants());
                jsonObject.put("crafted", statPlayer.getCrafted());
                jsonObject.put("placed", statPlayer.getPlaced());
                jsonObject.put("broken", statPlayer.getBroken());
                jsonObject.put("destroyed", statPlayer.getDestroyed());
                jsonArray.put(jsonObject);
            }
            final PrintWriter printWriter = new PrintWriter(statsFile.toFile());
            printWriter.println(jsonArray.toString(4));
            printWriter.close();
        } catch (IOException exception) {
            exception.printStackTrace();
        }
    }

    public PlayerManager getPlayerManager() {
        return playerManager;
    }

    public void insertScheduler(final Player player, final int id) {
        schedulers.put(player, id);
    }

    public void removeScheduler(final Player player) {
        getServer().getScheduler().cancelTask(schedulers.get(player));
        schedulers.remove(player);
    }
}
