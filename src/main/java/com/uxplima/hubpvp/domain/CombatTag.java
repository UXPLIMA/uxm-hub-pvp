package com.uxplima.hubpvp.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record CombatTag(UUID owner, Instant expiresAt) {

    public CombatTag {
        Objects.requireNonNull(owner, "owner");
        Objects.requireNonNull(expiresAt, "expiresAt");
    }

    public boolean isActiveAt(Instant now) {
        Objects.requireNonNull(now, "now");
        return now.isBefore(expiresAt);
    }

    public java.time.Duration remainingAt(Instant now) {
        Objects.requireNonNull(now, "now");
        java.time.Duration left = java.time.Duration.between(now, expiresAt);
        return left.isNegative() ? java.time.Duration.ZERO : left;
    }
}
