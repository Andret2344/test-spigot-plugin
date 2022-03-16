package eu.andret.plugins.testplugin.player;

import org.bukkit.entity.Player;

import java.util.Objects;

public class StatPlayer {
    private int kills;
    private int deaths;
    private int enchants;
    private int crafted;
    private int placed;
    private int broken;
    private int destroyed;
    private final Player player;

    StatPlayer(final Player player) {
        this.player = player;
    }

    StatPlayer(final Player player, final int kills, final int deaths,  final int enchants, final int crafted,
               final int placed, final int broken, final int destroyed) {
        this(player);
        this.kills = kills;
        this.deaths = deaths;
        this.enchants = enchants;
        this.crafted = crafted;
        this.placed = placed;
        this.broken = broken;
        this.destroyed = destroyed;
    }

    public int getKills() {
        return kills;
    }

    public int getDeaths() {
        return deaths;
    }

    public int getEnchants() {
        return enchants;
    }

    public int getCrafted() {
        return crafted;
    }

    public int getPlaced() {
        return placed;
    }

    public int getBroken() {
        return broken;
    }

    public int getDestroyed() {
        return destroyed;
    }

    public Player getPlayer() {
        return player;
    }

    // ===============

    public void addKill() {
        kills++;
    }

    public void addDeath() {
        deaths++;
    }

    public void addEnchant() {
        enchants++;
    }

    public void addCrafted() {
        crafted++;
    }

    public void addPlaced() {
        placed++;
    }

    public void addBroken() {
        broken++;
    }

    public void addDestroyed() {
        destroyed++;
    }

    @Override
    public String toString() {
        return "StatPlayer{" +
                "kills=" + kills +
                ", deaths=" + deaths +
                ", enchants=" + enchants +
                ", crafted=" + crafted +
                ", placed=" + placed +
                ", broken=" + broken +
                ", destroyed=" + destroyed +
                ", player=" + player +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        StatPlayer that = (StatPlayer) o;
        return kills == that.kills
                && deaths == that.deaths
                && enchants == that.enchants
                && crafted == that.crafted
                && placed == that.placed
                && broken == that.broken
                && destroyed == that.destroyed
                && Objects.equals(player, that.player);
    }

    @Override
    public int hashCode() {
        return Objects.hash(kills, deaths, enchants, crafted, placed, broken, destroyed, player);
    }
}
