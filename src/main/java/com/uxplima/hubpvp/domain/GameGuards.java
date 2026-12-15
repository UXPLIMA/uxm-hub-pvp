package com.uxplima.hubpvp.domain;

import java.util.List;
import java.util.Objects;

public record GameGuards(List<String> expressions) {

    public GameGuards {
        expressions = List.copyOf(expressions);
    }

    public static GameGuards none() {
        return new GameGuards(List.of());
    }

    public boolean isEmpty() {
        return expressions.isEmpty();
    }

    public static boolean sameGame(String written, String attacker, String victim) {
        Objects.requireNonNull(written, "written");
        Objects.requireNonNull(attacker, "attacker");
        Objects.requireNonNull(victim, "victim");
        return answered(written, attacker)
                && answered(written, victim)
                && attacker.strip().equals(victim.strip());
    }

    private static boolean answered(String written, String filled) {
        if (written.equals(filled) && written.indexOf('%') >= 0) {
            return false;
        }
        String answer = filled.strip();
        return !(answer.isEmpty()
                || "0".equals(answer)
                || "-".equals(answer)
                || "false".equalsIgnoreCase(answer)
                || "no".equalsIgnoreCase(answer));
    }
}
