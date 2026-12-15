package com.uxplima.hubpvp.application;

import java.util.Objects;
import java.util.Optional;

import com.uxplima.hubpvp.application.port.KnownPlayers;
import com.uxplima.hubpvp.application.port.StatsRepository;
import com.uxplima.uxmlib.board.BoardStore;
import com.uxplima.uxmlib.board.Leaderboard;
import com.uxplima.uxmlib.board.Standings;

public final class ErasePlayer {

    private final StatsRepository stats;
    private final KnownPlayers names;
    private final BoardStore boards;
    private final Standings standings;
    private final Leaderboard leaderboard;

    public ErasePlayer(
            StatsRepository stats,
            KnownPlayers names,
            BoardStore boards,
            Standings standings,
            Leaderboard leaderboard) {
        this.stats = Objects.requireNonNull(stats, "stats");
        this.names = Objects.requireNonNull(names, "names");
        this.boards = Objects.requireNonNull(boards, "boards");
        this.standings = Objects.requireNonNull(standings, "standings");
        this.leaderboard = Objects.requireNonNull(leaderboard, "leaderboard");
    }

    public Optional<String> erase(String name) {
        Objects.requireNonNull(name, "name");
        Optional<KnownPlayers.Known> found = names.named(name);
        found.ifPresent(known -> {
            stats.erase(known.player());
            boards.erase(known.player());
            if (standings.loaded(known.player())) {
                standings.load(known.player());
            }
            leaderboard.refresh();
        });
        return found.map(KnownPlayers.Known::name);
    }
}
