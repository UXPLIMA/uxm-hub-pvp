package com.uxplima.hubpvp.domain;

import java.util.Objects;

public record Anchor(String world, double x, double y, double z) {

    public Anchor {
        Objects.requireNonNull(world, "world");
        if (world.isBlank()) {
            throw new IllegalArgumentException("an anchor needs a world name");
        }
    }

    public double distanceSquaredTo(Anchor other) {
        Objects.requireNonNull(other, "other");
        if (!world.equals(other.world)) {
            return Double.POSITIVE_INFINITY;
        }
        double dx = x - other.x;
        double dy = y - other.y;
        double dz = z - other.z;
        return dx * dx + dy * dy + dz * dz;
    }

    public boolean isFurtherThan(Anchor other, double limit) {
        if (limit < 0.0d) {
            throw new IllegalArgumentException("a distance limit must not be negative, got: " + limit);
        }
        return distanceSquaredTo(other) > limit * limit;
    }
}
