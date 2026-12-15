package com.uxplima.hubpvp.domain;

import java.time.Duration;
import java.util.Objects;

public record ArenaRules(
        Duration enterWarmUp,
        Duration leaveWarmUp,
        double moveLimit,
        Duration combatTag,
        java.util.List<MoneyGrant> killMoney,
        AllowedCommands allowedWhileTagged,
        GameGuards handsOffWhen) {

    public ArenaRules {
        Objects.requireNonNull(enterWarmUp, "enterWarmUp");
        Objects.requireNonNull(leaveWarmUp, "leaveWarmUp");
        Objects.requireNonNull(combatTag, "combatTag");
        Objects.requireNonNull(allowedWhileTagged, "allowedWhileTagged");
        Objects.requireNonNull(handsOffWhen, "handsOffWhen");
        killMoney = java.util.List.copyOf(Objects.requireNonNull(killMoney, "killMoney"));
        requireNotNegative("warm-up.enter", enterWarmUp);
        requireNotNegative("warm-up.leave", leaveWarmUp);
        requireNotNegative("combat-tag.duration", combatTag);
        if (moveLimit < 0.0d) {
            throw new IllegalArgumentException("warm-up.move-limit must not be negative, got: " + moveLimit);
        }
    }

    public Duration warmUpFor(WarmUpDirection direction) {
        Objects.requireNonNull(direction, "direction");
        return direction == WarmUpDirection.ENABLING ? enterWarmUp : leaveWarmUp;
    }

    private static void requireNotNegative(String path, Duration value) {
        if (value.isNegative()) {
            throw new IllegalArgumentException(path + " must not be negative, got: " + value);
        }
    }
}
