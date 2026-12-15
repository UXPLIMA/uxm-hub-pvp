package com.uxplima.hubpvp.application;

import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import com.uxplima.hubpvp.application.message.Keys;
import com.uxplima.hubpvp.application.port.GlowIndicator;
import com.uxplima.hubpvp.application.port.InventoryVault;
import com.uxplima.hubpvp.application.port.Moment;
import com.uxplima.hubpvp.application.port.PlayerFeedback;
import com.uxplima.hubpvp.application.port.PvpArena;
import com.uxplima.hubpvp.domain.SavedInventory;
import com.uxplima.hubpvp.domain.event.PvpEvent;

public final class EnterPvp {

    private final PvpArena arena;
    private final InventoryVault vault;
    private final PvpSessions sessions;
    private final GlowIndicator glow;
    private final PlayerFeedback feedback;

    public EnterPvp(
            PvpArena arena, InventoryVault vault, PvpSessions sessions, GlowIndicator glow, PlayerFeedback feedback) {
        this.arena = Objects.requireNonNull(arena, "arena");
        this.vault = Objects.requireNonNull(vault, "vault");
        this.sessions = Objects.requireNonNull(sessions, "sessions");
        this.glow = Objects.requireNonNull(glow, "glow");
        this.feedback = Objects.requireNonNull(feedback, "feedback");
    }

    public CompletableFuture<PvpEvent.Entered> run(UUID player) {
        Objects.requireNonNull(player, "player");

        return arena.takeInventory(player)
                .thenCompose(saved -> store(player, saved))
                .exceptionally(failure -> {
                    abandon(player);
                    return null;
                });
    }

    private CompletableFuture<PvpEvent.Entered> store(UUID player, SavedInventory saved) {
        return vault.store(player, saved).handle((stored, storeFailed) -> {
            if (storeFailed != null) {
                var ignored = arena.returnInventory(player, saved);
                abandon(player);
                return null;
            }
            arena.giveKit(player);
            sessions.markOn(player);
            glow.show(player);
            feedback.fire(player, Moment.PVP_ON);
            return new PvpEvent.Entered(player);
        });
    }

    private void abandon(UUID player) {
        sessions.markOff(player);
        feedback.tell(player, Keys.PVP_STORE_FAILED);
    }
}
