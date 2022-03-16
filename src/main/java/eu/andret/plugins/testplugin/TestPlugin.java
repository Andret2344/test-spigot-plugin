package eu.andret.plugins.testplugin;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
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

    private final Map<UUID, Integer> deaths = new HashMap<>();
    private final Map<UUID, Integer> kills = new HashMap<>();


    @Override
    public void onEnable() {
        saveDefaultConfig();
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
                final int killsCount = jsonObject.getInt("kills");
                final int deathsCount = jsonObject.getInt("deaths");
                kills.put(uuid, killsCount);
                deaths.put(uuid, deathsCount);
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
            for (final Map.Entry<UUID, Integer> entry : deaths.entrySet()) {
                final UUID uuid = entry.getKey();
                final int deathsCount = entry.getValue();
                final int killsCount = kills.get(uuid);
                final JSONObject jsonObject = new JSONObject();
                jsonObject.put("uuid", uuid);
                jsonObject.put("kills", killsCount);
                jsonObject.put("deaths", deathsCount);
                jsonArray.put(jsonObject);
            }
            final PrintWriter printWriter = new PrintWriter(statsFile.toFile());
            printWriter.println(jsonArray.toString(4));
            printWriter.close();
        } catch (IOException exception) {
            exception.printStackTrace();
        }
    }

    public int getDeaths(final UUID uuid) {
        return deaths.getOrDefault(uuid, 0);
    }

    public int getKills(final UUID uuid) {
        return deaths.getOrDefault(uuid, 0);
    }

    public void addDeath(final UUID uuid) {
        deaths.put(uuid, deaths.getOrDefault(uuid, 0) + 1);
    }

    public void addKill(final UUID uuid) {
        kills.put(uuid, kills.getOrDefault(uuid, 0) + 1);
    }
}
