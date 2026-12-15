package com.uxplima.hubpvp.adapter.inbound.listener;

import java.util.Objects;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;

import com.uxplima.hubpvp.adapter.inbound.Anchors;
import com.uxplima.hubpvp.adapter.outbound.ToggleItems;
import com.uxplima.hubpvp.application.TogglePvp;
import org.jspecify.annotations.Nullable;

public final class ToggleItemListener implements Listener {

    private final TogglePvp togglePvp;
    private final ToggleItems toggleItems;

    public ToggleItemListener(TogglePvp togglePvp, ToggleItems toggleItems) {
        this.togglePvp = Objects.requireNonNull(togglePvp, "togglePvp");
        this.toggleItems = Objects.requireNonNull(toggleItems, "toggleItems");
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND || event.getAction() == Action.PHYSICAL) {
            return;
        }
        if (!toggleItems.isToggle(event.getItem())) {
            return;
        }
        event.setCancelled(true);

        Player player = event.getPlayer();
        @Nullable Location where = player.getLocation();
        if (where == null) {
            return;
        }
        togglePvp.press(player.getUniqueId(), Anchors.of(where));
    }
}
