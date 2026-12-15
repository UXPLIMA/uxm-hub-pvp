package com.uxplima.hubpvp.adapter.outbound;

import java.util.Locale;
import java.util.Objects;

import org.bukkit.OfflinePlayer;

import com.uxplima.hubpvp.application.CombatTagging;
import com.uxplima.hubpvp.application.PvpSessions;
import com.uxplima.hubpvp.application.port.StatsRepository;
import com.uxplima.hubpvp.domain.PvpStats;
import com.uxplima.uxmlib.board.BoardAnswers;
import com.uxplima.uxmlib.hook.placeholder.PlaceholderProvider;
import org.jspecify.annotations.Nullable;

public final class HubPvpPlaceholders implements PlaceholderProvider {

    public static final String IDENTIFIER = "uxmhubpvp";

    private final StatsRepository stats;
    private final PvpSessions sessions;
    private final CombatTagging tags;
    private final BoardAnswers boards;

    public HubPvpPlaceholders(StatsRepository stats, PvpSessions sessions, CombatTagging tags, BoardAnswers boards) {
        this.stats = Objects.requireNonNull(stats, "stats");
        this.sessions = Objects.requireNonNull(sessions, "sessions");
        this.tags = Objects.requireNonNull(tags, "tags");
        this.boards = Objects.requireNonNull(boards, "boards");
    }

    @Override
    public @Nullable String onRequest(@Nullable OfflinePlayer player, String parameter) {
        String request = parameter.toLowerCase(Locale.ROOT);
        if (boards.handles(request)) {
            return player == null
                    ? boards.answer(null, null, request)
                    : boards.answer(player.getUniqueId(), player.getName(), request);
        }
        if (player == null) {
            return null;
        }
        PvpStats record = stats.find(player.getUniqueId());

        return switch (request) {
            case "in_pvp" -> String.valueOf(sessions.isFighting(player.getUniqueId()));
            case "tagged" -> String.valueOf(tags.isMarked(player.getUniqueId()));
            case "kills" -> String.valueOf(record.kills());
            case "deaths" -> String.valueOf(record.deaths());
            case "ratio" -> Ratios.format(record.ratio());
            case "streak" -> String.valueOf(record.streak());
            case "best_streak" -> String.valueOf(record.bestStreak());
            default -> null;
        };
    }
}
