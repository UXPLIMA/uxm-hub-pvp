package com.uxplima.hubpvp.application;

import java.util.Objects;
import java.util.UUID;

import com.uxplima.hubpvp.domain.BoardKind;
import com.uxplima.uxmlib.board.Board;

public final class KillBoards {

    @FunctionalInterface
    public interface Counter {
        void add(UUID player, Board board, long amount);
    }

    private final Counter counter;

    public KillBoards(Counter counter) {
        this.counter = Objects.requireNonNull(counter, "counter");
    }

    public void kill(UUID player, int streak) {
        Objects.requireNonNull(player, "player");
        counter.add(player, BoardKind.KILLS.board(), 1);
        if (streak > 0) {
            counter.add(player, BoardKind.STREAK.board(), streak);
        }
    }
}
