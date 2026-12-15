package com.uxplima.hubpvp.adapter.inbound.listener;

import java.util.Objects;

import org.bukkit.Location;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;

import com.uxplima.hubpvp.adapter.inbound.Anchors;
import com.uxplima.hubpvp.application.TogglePvp;

public final class MovementListener implements Listener {

    private final TogglePvp togglePvp;

    public MovementListener(TogglePvp togglePvp) {
        this.togglePvp = Objects.requireNonNull(togglePvp, "togglePvp");
    }

    @EventHandler(ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        Location from = event.getFrom();
        Location to = event.getTo();
        if (from.getBlockX() == to.getBlockX()
                && from.getBlockY() == to.getBlockY()
                && from.getBlockZ() == to.getBlockZ()) {
            return;
        }
        togglePvp.moved(event.getPlayer().getUniqueId(), Anchors.of(to));
    }
}
