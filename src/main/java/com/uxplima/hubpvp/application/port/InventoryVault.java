package com.uxplima.hubpvp.application.port;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import com.uxplima.hubpvp.domain.SavedInventory;

public interface InventoryVault {

    CompletableFuture<Void> store(UUID player, SavedInventory inventory);

    Optional<SavedInventory> find(UUID player);

    void forget(UUID player);

    Collection<UUID> holders();
}
