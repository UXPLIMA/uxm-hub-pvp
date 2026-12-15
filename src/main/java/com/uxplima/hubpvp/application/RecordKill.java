package com.uxplima.hubpvp.application;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Supplier;

import com.uxplima.hubpvp.application.port.CoinPurse;
import com.uxplima.hubpvp.application.port.Moment;
import com.uxplima.hubpvp.application.port.PlayerFeedback;
import com.uxplima.hubpvp.application.port.StatsRepository;
import com.uxplima.hubpvp.domain.ArenaRules;
import com.uxplima.hubpvp.domain.MoneyGrant;
import com.uxplima.hubpvp.domain.PvpStats;
import com.uxplima.hubpvp.domain.event.PvpEvent;

public final class RecordKill {

    private final StatsRepository stats;
    private final CoinPurse purse;
    private final PlayerFeedback feedback;
    private final Supplier<ArenaRules> rules;
    private final KillBoards boards;

    public RecordKill(
            StatsRepository stats,
            CoinPurse purse,
            PlayerFeedback feedback,
            Supplier<ArenaRules> rules,
            KillBoards boards) {
        this.stats = Objects.requireNonNull(stats, "stats");
        this.purse = Objects.requireNonNull(purse, "purse");
        this.feedback = Objects.requireNonNull(feedback, "feedback");
        this.rules = Objects.requireNonNull(rules, "rules");
        this.boards = Objects.requireNonNull(boards, "boards");
    }

    public PvpEvent.Killed run(UUID killer, String killerName, UUID victim, String victimName) {
        Objects.requireNonNull(killer, "killer");
        Objects.requireNonNull(killerName, "killerName");
        Objects.requireNonNull(victim, "victim");
        Objects.requireNonNull(victimName, "victimName");

        PvpStats scored = stats.find(killer).withKill();
        stats.save(scored);
        boards.kill(killer, scored.streak());
        PvpStats beaten = die(victim);

        List<MoneyGrant> money = rules.get().killMoney();
        boolean paid = purse.pay(killer, money);

        feedback.fire(killer, Moment.KILL, Map.of("victim", victimName, "streak", String.valueOf(scored.streak())));
        if (paid && !money.isEmpty()) {
            feedback.fire(killer, Moment.KILL_PAID, Map.of("coins", written(money)));
        }
        feedback.fire(victim, Moment.DEATH, Map.of("killer", killerName));

        return new PvpEvent.Killed(killer, victim, scored, beaten);
    }

    public PvpStats death(UUID victim) {
        Objects.requireNonNull(victim, "victim");
        return die(victim);
    }

    private PvpStats die(UUID victim) {
        PvpStats beaten = stats.find(victim).withDeath();
        stats.save(beaten);
        return beaten;
    }

    private static String written(List<MoneyGrant> money) {
        List<String> parts = new ArrayList<>(money.size());
        for (MoneyGrant paid : money) {
            parts.add(paid.written());
        }
        return String.join(", ", parts);
    }
}
