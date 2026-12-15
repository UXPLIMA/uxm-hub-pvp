package com.uxplima.hubpvp.domain;

import java.util.Objects;

public record SavedInventory(String items, int heldSlot) {

    private static final int HOT_BAR_SIZE = 9;

    public SavedInventory {
        Objects.requireNonNull(items, "items");
        if (items.isBlank()) {
            throw new IllegalArgumentException("a saved inventory must carry an encoding, even for an empty one");
        }
        if (heldSlot < 0 || heldSlot >= HOT_BAR_SIZE) {
            throw new IllegalArgumentException("the held slot must be inside the hot bar, got: " + heldSlot);
        }
    }
}
