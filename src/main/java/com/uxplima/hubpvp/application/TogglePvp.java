package com.uxplima.hubpvp.application;

import java.time.Duration;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Supplier;

import com.uxplima.hubpvp.application.port.Moment;
import com.uxplima.hubpvp.application.port.PlayerFeedback;
import com.uxplima.hubpvp.application.port.WarmUpTimer;
import com.uxplima.hubpvp.domain.Anchor;
import com.uxplima.hubpvp.domain.ArenaRules;
import com.uxplima.hubpvp.domain.LeaveReason;
import com.uxplima.hubpvp.domain.PvpState;
import com.uxplima.hubpvp.domain.WarmUpDirection;

public final class TogglePvp {

    private final PvpSessions sessions;
    private final WarmUpTimer warmUps;
    private final EnterPvp enterPvp;
    private final LeavePvp leavePvp;
    private final PlayerFeedback feedback;
    private final Supplier<ArenaRules> rules;

    public TogglePvp(
            PvpSessions sessions,
            WarmUpTimer warmUps,
            EnterPvp enterPvp,
            LeavePvp leavePvp,
            PlayerFeedback feedback,
            Supplier<ArenaRules> rules) {
        this.sessions = Objects.requireNonNull(sessions, "sessions");
        this.warmUps = Objects.requireNonNull(warmUps, "warmUps");
        this.enterPvp = Objects.requireNonNull(enterPvp, "enterPvp");
        this.leavePvp = Objects.requireNonNull(leavePvp, "leavePvp");
        this.feedback = Objects.requireNonNull(feedback, "feedback");
        this.rules = Objects.requireNonNull(rules, "rules");
    }

    public sealed interface Outcome {

        record Counting(WarmUpDirection direction, Duration duration) implements Outcome {}

        record Stopped() implements Outcome {}

        record Immediate(WarmUpDirection direction) implements Outcome {}
    }

    public Outcome press(UUID player, Anchor where) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(where, "where");

        return switch (sessions.stateOf(player)) {
            case PvpState.WarmingUp ignored -> stop(player);
            case PvpState.Off ignored -> begin(player, where, WarmUpDirection.ENABLING);
            case PvpState.On ignored -> begin(player, where, WarmUpDirection.DISABLING);
        };
    }

    public void moved(UUID player, Anchor now) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(now, "now");

        if (!(sessions.stateOf(player) instanceof PvpState.WarmingUp warmingUp)) {
            return;
        }
        if (!warmingUp.anchor().isFurtherThan(now, rules.get().moveLimit())) {
            return;
        }
        warmUps.cancel(player);
        restore(player, warmingUp.direction());
        feedback.fire(player, Moment.WARM_UP_MOVED);
    }

    private Outcome begin(UUID player, Anchor where, WarmUpDirection direction) {
        Duration duration = rules.get().warmUpFor(direction);
        if (duration.isZero()) {
            finish(player, direction);
            return new Outcome.Immediate(direction);
        }

        sessions.beginWarmUp(player, direction, where);
        warmUps.start(player, duration, direction == WarmUpDirection.ENABLING, () -> finish(player, direction));
        feedback.fire(
                player,
                direction == WarmUpDirection.ENABLING ? Moment.WARM_UP_ENTERING : Moment.WARM_UP_LEAVING,
                Map.of("seconds", String.valueOf(duration.toSeconds())));
        return new Outcome.Counting(direction, duration);
    }

    private Outcome stop(UUID player) {
        PvpState.WarmingUp warmingUp = (PvpState.WarmingUp) sessions.stateOf(player);
        warmUps.cancel(player);
        restore(player, warmingUp.direction());
        feedback.fire(player, Moment.WARM_UP_CANCELLED);
        return new Outcome.Stopped();
    }

    private void restore(UUID player, WarmUpDirection direction) {
        if (direction == WarmUpDirection.ENABLING) {
            sessions.markOff(player);
        } else {
            sessions.markOn(player);
        }
    }

    private void finish(UUID player, WarmUpDirection direction) {
        if (direction == WarmUpDirection.ENABLING) {
            var ignored = enterPvp.run(player);
        } else {
            leavePvp.run(player, LeaveReason.TOGGLED);
        }
    }
}
