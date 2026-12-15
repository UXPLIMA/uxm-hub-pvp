package com.uxplima.hubpvp.adapter.inbound.listener;

import java.util.Objects;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import com.uxplima.hubpvp.adapter.outbound.PluginSettings;
import com.uxplima.hubpvp.adapter.outbound.ToggleItems;
import com.uxplima.hubpvp.application.CombatTagging;
import com.uxplima.hubpvp.application.LeavePvp;
import com.uxplima.hubpvp.application.RecordKill;
import com.uxplima.hubpvp.application.RecoverInventory;
import com.uxplima.hubpvp.domain.LeaveReason;

public final class SessionListener implements Listener {

    private final LeavePvp leavePvp;
    private final RecoverInventory recoverInventory;
    private final RecordKill recordKill;
    private final CombatTagging tags;
    private final ToggleItems toggleItems;
    private final PluginSettings settings;

    public SessionListener(
            LeavePvp leavePvp,
            RecoverInventory recoverInventory,
            RecordKill recordKill,
            CombatTagging tags,
            ToggleItems toggleItems,
            PluginSettings settings) {
        this.leavePvp = Objects.requireNonNull(leavePvp, "leavePvp");
        this.recoverInventory = Objects.requireNonNull(recoverInventory, "recoverInventory");
        this.recordKill = Objects.requireNonNull(recordKill, "recordKill");
        this.tags = Objects.requireNonNull(tags, "tags");
        this.toggleItems = Objects.requireNonNull(toggleItems, "toggleItems");
        this.settings = Objects.requireNonNull(settings, "settings");
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        recoverInventory.run(player.getUniqueId());

        PluginSettings.ToggleItem toggle = settings.current().toggleItem();
        if (toggle.enabled() && toggle.giveOnJoin()) {
            toggleItems.placeIn(player);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        if (tags.isMarked(player.getUniqueId())) {
            recordKill.death(player.getUniqueId());
        }
        tags.clear(player.getUniqueId());
        leavePvp.run(player.getUniqueId(), LeaveReason.QUIT);
    }
}
