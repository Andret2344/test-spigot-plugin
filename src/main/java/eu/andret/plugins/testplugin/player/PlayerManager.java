package eu.andret.plugins.testplugin.player;

import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public final class PlayerManager {
    private final Map<Player, StatPlayer> players = new HashMap<>();

    public StatPlayer getStatPlayer(final Player player) {
        if (players.containsKey(player)) {
            return players.get(player);
        }
        StatPlayer statPlayer = new StatPlayer(player);
        players.put(player, statPlayer);
        return statPlayer;
    }

    public Collection<StatPlayer> getStatPlayers() {
        return players.values();
    }

    public void insertPlayer(final Player player, final int kills, final int deaths,  final int enchants,
                             final int crafted, final int placed, final int broken, final int destroyed) {
        players.put(player, new StatPlayer(player, kills, deaths, enchants, crafted, placed, broken, destroyed));
    }
}
