package com.uxplima.hubpvp.application;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.uxplima.hubpvp.domain.BoardKind;
import com.uxplima.uxmlib.board.Board;
import org.junit.jupiter.api.Test;

class KillBoardsTest {

    private static final UUID ALEX = UUID.randomUUID();

    @Test
    void aKillCountsOneAndPutsTheStreakOnItsRecord() {
        List<String> added = new ArrayList<>();
        KillBoards boards = new KillBoards((player, board, amount) -> added.add(board.word() + "=" + amount));

        boards.kill(ALEX, 3);
        boards.kill(ALEX, 0);

        assertThat(added).containsExactly("kills=1", "streak=3", "kills=1");
    }

    @Test
    void killsCountAndTheStreakIsARecord() {
        assertThat(BoardKind.KILLS.board().kind()).isEqualTo(Board.Kind.COUNTER);
        assertThat(BoardKind.STREAK.board().kind()).isEqualTo(Board.Kind.RECORD);
        assertThat(BoardKind.byWord("streak")).contains(BoardKind.STREAK);
    }
}
