package com.uxplima.hubpvp.adapter.inbound.listener;

import java.util.Map;
import java.util.Objects;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;

import com.uxplima.hubpvp.application.CombatTagging;
import com.uxplima.hubpvp.application.message.Keys;
import com.uxplima.hubpvp.application.port.PlayerFeedback;

public final class CommandGuardListener implements Listener {

    public static final String BYPASS = "uxmhubpvp.bypass.commands";

    private final CombatTagging tags;
    private final PlayerFeedback feedback;

    public CommandGuardListener(CombatTagging tags, PlayerFeedback feedback) {
        this.tags = Objects.requireNonNull(tags, "tags");
        this.feedback = Objects.requireNonNull(feedback, "feedback");
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onCommand(PlayerCommandPreprocessEvent event) {
        Player player = event.getPlayer();
        if (player.hasPermission(BYPASS) || tags.permits(player.getUniqueId(), event.getMessage())) {
            return;
        }
        event.setCancelled(true);
        feedback.tell(
                player.getUniqueId(),
                Keys.COMMAND_BLOCKED,
                Map.of(
                        "seconds",
                        String.valueOf(Math.max(
                                1L, tags.remaining(player.getUniqueId()).toSeconds()))));
    }
}
