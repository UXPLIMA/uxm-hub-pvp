package com.uxplima.hubpvp.domain;

import java.util.Arrays;
import java.util.Objects;
import java.util.Optional;

import com.uxplima.uxmlib.board.Board;

public enum BoardKind {
    KILLS("kills"),
    STREAK("streak");

    private final String word;

    BoardKind(String word) {
        this.word = word;
    }

    public Board board() {
        return switch (this) {
            case KILLS -> Boards.KILLS;
            case STREAK -> Boards.STREAK;
        };
    }

    public String word() {
        return word;
    }

    public static Optional<BoardKind> byWord(String word) {
        Objects.requireNonNull(word, "word");
        return Arrays.stream(values()).filter(kind -> kind.word.equals(word)).findFirst();
    }

    private static final class Boards {

        static final Board KILLS = Board.counter("kills");
        static final Board STREAK = Board.record("streak");

        private Boards() {}
    }
}
