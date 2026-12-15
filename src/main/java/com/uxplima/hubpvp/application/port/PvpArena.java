package com.uxplima.hubpvp.application.port;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import com.uxplima.hubpvp.domain.SavedInventory;

public interface PvpArena {

    CompletableFuture<SavedInventory> takeInventory(UUID player);

    void giveKit(UUID player);

    CompletableFuture<Void> returnInventory(UUID player, SavedInventory saved);
}
