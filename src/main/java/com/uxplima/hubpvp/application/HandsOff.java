package com.uxplima.hubpvp.application;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import com.uxplima.hubpvp.application.port.Placeholders;
import com.uxplima.hubpvp.domain.GameGuards;

public final class HandsOff {

    private final Placeholders placeholders;

    public HandsOff(Placeholders placeholders) {
        this.placeholders = Objects.requireNonNull(placeholders, "placeholders");
    }

    public boolean covers(UUID attacker, UUID victim, GameGuards guards) {
        Objects.requireNonNull(attacker, "attacker");
        Objects.requireNonNull(victim, "victim");
        Objects.requireNonNull(guards, "guards");
        for (String guard : guards.expressions()) {
            Optional<String> attackerAnswer = placeholders.fill(attacker, guard);
            Optional<String> victimAnswer = placeholders.fill(victim, guard);
            if (attackerAnswer.isPresent()
                    && victimAnswer.isPresent()
                    && GameGuards.sameGame(guard, attackerAnswer.get(), victimAnswer.get())) {
                return true;
            }
        }
        return false;
    }
}
