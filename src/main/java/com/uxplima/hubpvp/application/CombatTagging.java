package com.uxplima.hubpvp.application;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

import com.uxplima.hubpvp.domain.ArenaRules;
import com.uxplima.hubpvp.domain.CombatTag;

public final class CombatTagging {

    private final Map<UUID, CombatTag> tags = new ConcurrentHashMap<>();
    private final Supplier<ArenaRules> rules;
    private final Clock clock;

    public CombatTagging(Supplier<ArenaRules> rules, Clock clock) {
        this.rules = Objects.requireNonNull(rules, "rules");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    public List<UUID> mark(UUID attacker, UUID victim) {
        Objects.requireNonNull(attacker, "attacker");
        Objects.requireNonNull(victim, "victim");
        Duration length = rules.get().combatTag();
        if (length.isZero()) {
            return List.of();
        }
        Instant until = clock.instant().plus(length);
        List<UUID> newlyMarked = new ArrayList<>(2);
        if (!isMarked(attacker)) {
            newlyMarked.add(attacker);
        }
        if (!isMarked(victim)) {
            newlyMarked.add(victim);
        }
        extend(attacker, until);
        extend(victim, until);
        return List.copyOf(newlyMarked);
    }

    public boolean isMarked(UUID player) {
        Objects.requireNonNull(player, "player");
        return find(player).isPresent();
    }

    public Duration remaining(UUID player) {
        Objects.requireNonNull(player, "player");
        return find(player).map(tag -> tag.remainingAt(clock.instant())).orElse(Duration.ZERO);
    }

    public boolean permits(UUID player, String rawCommand) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(rawCommand, "rawCommand");
        return !isMarked(player) || rules.get().allowedWhileTagged().permits(rawCommand);
    }

    public void clear(UUID player) {
        Objects.requireNonNull(player, "player");
        tags.remove(player);
    }

    private java.util.Optional<CombatTag> find(UUID player) {
        CombatTag tag = tags.get(player);
        if (tag == null) {
            return java.util.Optional.empty();
        }
        if (!tag.isActiveAt(clock.instant())) {
            tags.remove(player, tag);
            return java.util.Optional.empty();
        }
        return java.util.Optional.of(tag);
    }

    private void extend(UUID player, Instant until) {
        tags.merge(
                player,
                new CombatTag(player, until),
                (existing, fresh) -> existing.expiresAt().isAfter(fresh.expiresAt()) ? existing : fresh);
    }
}
