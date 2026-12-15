package com.uxplima.hubpvp.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;

import org.junit.jupiter.api.Test;

class PvpRulesTest {

    private final UUID alex = UUID.randomUUID();

    @Test
    void killsGrowTheStreakAndADeathEndsItButKeepsTheBest() {
        PvpStats stats = PvpStats.empty(alex)
                .withKill()
                .withKill()
                .withKill()
                .withDeath()
                .withKill();

        assertThat(stats).isEqualTo(new PvpStats(alex, 4, 1, 1, 3));
        assertThat(stats.ratio()).isEqualTo(4.0);
    }

    @Test
    void theRatioWithoutDeathsIsTheKills() {
        assertThat(PvpStats.empty(alex).withKill().withKill().ratio()).isEqualTo(2.0);
        assertThat(PvpStats.empty(alex).ratio()).isZero();
    }

    @Test
    void impossibleStatsAreRefused() {
        assertThatThrownBy(() -> new PvpStats(alex, -1, 0, 0, 0)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new PvpStats(alex, 5, 0, 4, 3)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void aCommandIsKnownByItsLabelWithoutSlashNamespaceOrArguments() {
        assertThat(AllowedCommands.labelOf("  /Minecraft:TELL Steve hi")).isEqualTo("tell");
        assertThat(AllowedCommands.none().permits("/tell")).isFalse();
    }

    @Test
    void twoPlayersAreInTheSameGameOnlyWhenBothAnswersSaySomethingAndAgree() {
        assertThat(GameGuards.sameGame("%arena%", "red", "red")).isTrue();
        assertThat(GameGuards.sameGame("%arena%", "red", "blue")).isFalse();
        assertThat(GameGuards.sameGame("%arena%", "", "")).isFalse();
        assertThat(GameGuards.sameGame("%arena%", "false", "false")).isFalse();
        assertThat(GameGuards.sameGame("%arena%", "%arena%", "%arena%")).isFalse();
    }

    @Test
    void aWarmUpOutOfPvpStillCountsAsFighting() {
        Anchor anchor = new Anchor("world", 0, 64, 0);

        assertThat(new PvpState.WarmingUp(WarmUpDirection.DISABLING, anchor).isFighting())
                .isTrue();
        assertThat(new PvpState.WarmingUp(WarmUpDirection.ENABLING, anchor).isFighting())
                .isFalse();
        assertThat(PvpState.On.instance().isFighting()).isTrue();
    }

    @Test
    void aSavedInventoryKeepsAHotBarSlot() {
        assertThatThrownBy(() -> new SavedInventory("base64", 9)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new SavedInventory(" ", 0)).isInstanceOf(IllegalArgumentException.class);
    }
}
