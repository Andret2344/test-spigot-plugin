package eu.andret.plugins.testplugin.player;

import org.bukkit.entity.Player;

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
}
