package com.uxplima.hubpvp.application;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import com.uxplima.hubpvp.application.message.Keys;
import com.uxplima.hubpvp.application.port.InventoryVault;
import com.uxplima.hubpvp.application.port.PlayerFeedback;
import com.uxplima.hubpvp.application.port.PvpArena;
import com.uxplima.hubpvp.domain.SavedInventory;

public final class RecoverInventory {

    private final PvpArena arena;
    private final InventoryVault vault;
    private final PvpSessions sessions;
    private final PlayerFeedback feedback;

    public RecoverInventory(PvpArena arena, InventoryVault vault, PvpSessions sessions, PlayerFeedback feedback) {
        this.arena = Objects.requireNonNull(arena, "arena");
        this.vault = Objects.requireNonNull(vault, "vault");
        this.sessions = Objects.requireNonNull(sessions, "sessions");
        this.feedback = Objects.requireNonNull(feedback, "feedback");
    }

    public Optional<SavedInventory> run(UUID player) {
        Objects.requireNonNull(player, "player");

        if (sessions.isFighting(player)) {
            return Optional.empty();
        }
        Optional<SavedInventory> saved = vault.find(player);
        saved.ifPresent(inventory -> {
            var ignored = arena.returnInventory(player, inventory).thenRun(() -> {
                vault.forget(player);
                feedback.tell(player, Keys.PVP_RECOVERED);
            });
        });
        return saved;
    }
}
