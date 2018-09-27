package eu.andret.test.player;

import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;

public final class PlayerManager {
	private static Map<Player, LocalPlayer> players = new HashMap<>();

	private PlayerManager() {
	}

	public static class LocalPlayerBuilder {
		private int kills;
		private int deaths;
		private int enchants;
		private int crafted;
		private int placed;
		private int broken;
		private int destroyed;
		private final Player player;

		public LocalPlayerBuilder(Player player) {
			this.player = player;
		}

		public LocalPlayerBuilder kills(int kills) {
			this.kills = kills;
			return this;
		}

		public LocalPlayerBuilder deaths(int deaths) {
			this.deaths = deaths;
			return this;
		}

		public LocalPlayerBuilder enchants(int enchants) {
			this.enchants = enchants;
			return this;
		}

		public LocalPlayerBuilder crafted(int crafted) {
			this.crafted = crafted;
			return this;
		}

		public LocalPlayerBuilder placed(int placed) {
			this.placed = placed;
			return this;
		}

		public LocalPlayerBuilder broken(int broken) {
			this.broken = broken;
			return this;
		}

		public LocalPlayerBuilder destroyed(int destroyed) {
			this.destroyed = destroyed;
			return this;
		}

		public LocalPlayer build() {
			LocalPlayer localPlayer =
					new LocalPlayer(player, kills, deaths, enchants, crafted, placed, broken, destroyed);
			if (players.containsKey(player)) {
				return players.get(player);
			}
			players.put(player, localPlayer);
			return localPlayer;
		}
	}

	public static LocalPlayer getLocalPlayer(Player player) {
		if (players.containsKey(player)) {
			return players.get(player);
		}
		LocalPlayer localPlayer = new LocalPlayer(player);
		players.put(player, localPlayer);
		return localPlayer;
	}
}
