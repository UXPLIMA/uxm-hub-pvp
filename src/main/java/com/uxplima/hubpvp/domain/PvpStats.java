package com.uxplima.hubpvp.domain;

import java.util.Objects;
import java.util.UUID;

public record PvpStats(UUID owner, int kills, int deaths, int streak, int bestStreak) {

    public PvpStats {
        Objects.requireNonNull(owner, "owner");
        requireNotNegative("kills", kills);
        requireNotNegative("deaths", deaths);
        requireNotNegative("streak", streak);
        requireNotNegative("bestStreak", bestStreak);
        if (streak > bestStreak) {
            throw new IllegalArgumentException("a streak of " + streak + " cannot beat a best of " + bestStreak);
        }
    }

    public static PvpStats empty(UUID owner) {
        return new PvpStats(owner, 0, 0, 0, 0);
    }

    public PvpStats withKill() {
        int grown = streak + 1;
        return new PvpStats(owner, kills + 1, deaths, grown, Math.max(bestStreak, grown));
    }

    public PvpStats withDeath() {
        return new PvpStats(owner, kills, deaths + 1, 0, bestStreak);
    }

    public double ratio() {
        return deaths == 0 ? kills : (double) kills / deaths;
    }

    private static void requireNotNegative(String field, int value) {
        if (value < 0) {
            throw new IllegalArgumentException(field + " must not be negative, got: " + value);
        }
    }
}
