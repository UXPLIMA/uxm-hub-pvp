package com.uxplima.hubpvp.application;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import com.uxplima.hubpvp.domain.AllowedCommands;
import com.uxplima.hubpvp.domain.ArenaRules;
import com.uxplima.hubpvp.domain.GameGuards;
import org.junit.jupiter.api.Test;

class CombatTaggingTest {

    private final UUID attacker = UUID.randomUUID();
    private final UUID victim = UUID.randomUUID();
    private final Moving clock = new Moving();
    private Duration tagLength = Duration.ofSeconds(10);

    private CombatTagging tagging() {
        return new CombatTagging(
                () -> new ArenaRules(
                        Duration.ofSeconds(3),
                        Duration.ofSeconds(3),
                        0.5,
                        tagLength,
                        List.of(),
                        new AllowedCommands(Set.of("msg", "Essentials:R")),
                        GameGuards.none()),
                clock);
    }

    @Test
    void aHitTagsBothPlayersOnceAndTheTagRunsOut() {
        CombatTagging tagging = tagging();

        assertThat(tagging.mark(attacker, victim)).containsExactly(attacker, victim);
        assertThat(tagging.mark(attacker, victim)).isEmpty();
        clock.advance(Duration.ofSeconds(9));
        assertThat(tagging.remaining(victim)).isEqualTo(Duration.ofSeconds(1));
        clock.advance(Duration.ofSeconds(1));
        assertThat(tagging.isMarked(victim)).isFalse();
    }

    @Test
    void aNewHitExtendsTheTag() {
        CombatTagging tagging = tagging();
        tagging.mark(attacker, victim);
        clock.advance(Duration.ofSeconds(8));

        tagging.mark(attacker, victim);
        clock.advance(Duration.ofSeconds(8));

        assertThat(tagging.isMarked(attacker)).isTrue();
    }

    @Test
    void aTaggedPlayerMayRunOnlyTheAllowedCommands() {
        CombatTagging tagging = tagging();
        tagging.mark(attacker, victim);

        assertThat(tagging.permits(victim, "/msg Steve run")).isTrue();
        assertThat(tagging.permits(victim, "/essentials:msg Steve")).isTrue();
        assertThat(tagging.permits(victim, "/R hi")).isTrue();
        assertThat(tagging.permits(victim, "/spawn")).isFalse();
        assertThat(tagging.permits(UUID.randomUUID(), "/spawn")).isTrue();
    }

    @Test
    void aZeroTagLengthTagsNobody() {
        tagLength = Duration.ZERO;
        CombatTagging tagging = tagging();

        assertThat(tagging.mark(attacker, victim)).isEmpty();
        assertThat(tagging.permits(victim, "/spawn")).isTrue();
    }

    @Test
    void clearingATagEndsItAtOnce() {
        CombatTagging tagging = tagging();
        tagging.mark(attacker, victim);

        tagging.clear(victim);

        assertThat(tagging.isMarked(victim)).isFalse();
        assertThat(tagging.isMarked(attacker)).isTrue();
    }

    private static final class Moving extends Clock {

        private Instant now = Instant.parse("2030-01-01T00:00:00Z");

        void advance(Duration by) {
            now = now.plus(by);
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return now;
        }
    }
}
