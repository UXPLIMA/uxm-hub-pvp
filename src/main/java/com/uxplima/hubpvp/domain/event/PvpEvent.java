package com.uxplima.hubpvp.domain.event;

import java.util.Objects;
import java.util.UUID;

import com.uxplima.hubpvp.domain.LeaveReason;
import com.uxplima.hubpvp.domain.PvpStats;

public sealed interface PvpEvent {

    UUID player();

    record Entered(UUID player) implements PvpEvent {
        public Entered {
            Objects.requireNonNull(player, "player");
        }
    }

    record Left(UUID player, LeaveReason reason) implements PvpEvent {
        public Left {
            Objects.requireNonNull(player, "player");
            Objects.requireNonNull(reason, "reason");
        }
    }

    record Killed(UUID player, UUID victim, PvpStats killerStats, PvpStats victimStats) implements PvpEvent {
        public Killed {
            Objects.requireNonNull(player, "player");
            Objects.requireNonNull(victim, "victim");
            Objects.requireNonNull(killerStats, "killerStats");
            Objects.requireNonNull(victimStats, "victimStats");
        }
    }
}
