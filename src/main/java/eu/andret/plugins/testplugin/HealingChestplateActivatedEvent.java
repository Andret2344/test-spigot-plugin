package eu.andret.plugins.testplugin;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class HealingChestplateActivatedEvent extends Event {
    private static final HandlerList handlers = new HandlerList();

    private final Player player;
    private final int healAmount;

    public HealingChestplateActivatedEvent(final Player player, final int healAmount) {
        this.player = player;
        this.healAmount = healAmount;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    public Player getPlayer() {
        return player;
    }

    public int getHealAmount() {
        return healAmount;
    }
}
