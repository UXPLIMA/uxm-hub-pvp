package com.uxplima.hubpvp.application;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import com.uxplima.hubpvp.application.port.GlowIndicator;
import com.uxplima.hubpvp.application.port.InventoryVault;
import com.uxplima.hubpvp.application.port.Moment;
import com.uxplima.hubpvp.application.port.PlayerFeedback;
import com.uxplima.hubpvp.application.port.PvpArena;
import com.uxplima.hubpvp.application.port.WarmUpTimer;
import com.uxplima.hubpvp.domain.LeaveReason;
import com.uxplima.hubpvp.domain.PvpState;
import com.uxplima.hubpvp.domain.SavedInventory;
import com.uxplima.hubpvp.domain.event.PvpEvent;

public final class LeavePvp {

    private final PvpArena arena;
    private final InventoryVault vault;
    private final PvpSessions sessions;
    private final GlowIndicator glow;
    private final PlayerFeedback feedback;
    private final WarmUpTimer warmUps;

    public LeavePvp(
            PvpArena arena,
            InventoryVault vault,
            PvpSessions sessions,
            GlowIndicator glow,
            PlayerFeedback feedback,
            WarmUpTimer warmUps) {
        this.arena = Objects.requireNonNull(arena, "arena");
        this.vault = Objects.requireNonNull(vault, "vault");
        this.sessions = Objects.requireNonNull(sessions, "sessions");
        this.glow = Objects.requireNonNull(glow, "glow");
        this.feedback = Objects.requireNonNull(feedback, "feedback");
        this.warmUps = Objects.requireNonNull(warmUps, "warmUps");
    }

    public Optional<PvpEvent.Left> run(UUID player, LeaveReason reason) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(reason, "reason");

        Optional<SavedInventory> saved = vault.find(player);
        if (saved.isEmpty() && !sessions.isFighting(player)) {
            if (sessions.stateOf(player) instanceof PvpState.WarmingUp) {
                sessions.markOff(player);
                warmUps.cancel(player);
            }
            return Optional.empty();
        }

        sessions.markOff(player);
        glow.hide(player);
        warmUps.cancel(player);

        saved.ifPresent(inventory -> {
            var ignored = arena.returnInventory(player, inventory).thenRun(() -> vault.forget(player));
        });

        if (reason != LeaveReason.QUIT) {
            feedback.fire(player, Moment.PVP_OFF);
        }
        return Optional.of(new PvpEvent.Left(player, reason));
    }
}
