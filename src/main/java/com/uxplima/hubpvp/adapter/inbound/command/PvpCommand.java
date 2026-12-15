package com.uxplima.hubpvp.adapter.inbound.command;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.stream.IntStream;

import org.bukkit.Location;
import org.bukkit.OfflinePlayer;
import org.bukkit.Server;
import org.bukkit.entity.Player;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;

import com.uxplima.hubpvp.adapter.inbound.Anchors;
import com.uxplima.hubpvp.adapter.outbound.PluginSettings;
import com.uxplima.hubpvp.adapter.outbound.Ratios;
import com.uxplima.hubpvp.application.TogglePvp;
import com.uxplima.hubpvp.application.message.Keys;
import com.uxplima.hubpvp.application.port.StatsRepository;
import com.uxplima.hubpvp.domain.BoardKind;
import com.uxplima.hubpvp.domain.PvpStats;
import com.uxplima.uxmlib.board.BoardPeriod;
import com.uxplima.uxmlib.board.Leaderboard;
import com.uxplima.uxmlib.command.Sender;
import com.uxplima.uxmlib.command.annotation.PlayerNames;
import com.uxplima.uxmlib.command.annotation.SuggestUsing;
import com.uxplima.uxmlib.command.annotation.annotations.Arg;
import com.uxplima.uxmlib.command.annotation.annotations.FromConfig;
import com.uxplima.uxmlib.command.annotation.annotations.Permission;
import com.uxplima.uxmlib.command.annotation.annotations.PlayerOnly;
import com.uxplima.uxmlib.command.annotation.annotations.Subcommand;
import com.uxplima.uxmlib.text.Text;
import com.uxplima.uxmlib.text.language.LanguageChoices;
import com.uxplima.uxmlib.text.language.LanguageNames;
import com.uxplima.uxmlib.text.language.LanguageSettings;
import com.uxplima.uxmlib.text.message.Messages;
import org.jspecify.annotations.Nullable;

@FromConfig(value = PvpCommand.KEY, fallbackName = "pvp", description = "Fight in the lobby")
@Permission("uxmhubpvp.use")
public final class PvpCommand {

    public static final String KEY = "pvp";

    private final TogglePvp togglePvp;
    private final StatsRepository stats;
    private final PluginSettings settings;
    private final Messages messages;
    private final Server server;
    private final Leaderboard leaderboard;
    private final LanguageChoices languageChoices;
    private final Supplier<LanguageSettings> languageSettings;

    public PvpCommand(
            TogglePvp togglePvp,
            StatsRepository stats,
            PluginSettings settings,
            Messages messages,
            Server server,
            Leaderboard leaderboard,
            LanguageChoices languageChoices,
            Supplier<LanguageSettings> languageSettings) {
        this.togglePvp = Objects.requireNonNull(togglePvp, "togglePvp");
        this.stats = Objects.requireNonNull(stats, "stats");
        this.settings = Objects.requireNonNull(settings, "settings");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.server = Objects.requireNonNull(server, "server");
        this.leaderboard = Objects.requireNonNull(leaderboard, "leaderboard");
        this.languageChoices = Objects.requireNonNull(languageChoices, "languageChoices");
        this.languageSettings = Objects.requireNonNull(languageSettings, "languageSettings");
    }

    @Subcommand("")
    @PlayerOnly
    public void toggle(Sender sender) {
        Player player = player(sender);
        @Nullable Location where = player.getLocation();
        if (where == null) {
            return;
        }
        togglePvp.press(player.getUniqueId(), Anchors.of(where));
    }

    @FromConfig(value = "stats", fallbackName = "stats", description = "Show a record")
    @Permission("uxmhubpvp.stats")
    public void stats(Sender sender, @Arg(value = "player", optional = true) String name) {
        OfflinePlayer subject = subjectOf(sender, name);
        if (subject == null) {
            messages.send(sender.bukkit(), Keys.UNKNOWN_PLAYER, Text.placeholder("name", name));
            return;
        }
        PvpStats record = stats.find(subject.getUniqueId());
        String shown = subject.getName() == null ? name : subject.getName();

        messages.send(sender.bukkit(), Keys.STATS_HEADER, Text.placeholder("name", shown));
        messages.send(
                sender.bukkit(),
                Keys.STATS_BODY,
                Text.placeholder("kills", String.valueOf(record.kills())),
                Text.placeholder("deaths", String.valueOf(record.deaths())),
                Text.placeholder("ratio", Ratios.format(record.ratio())));
        messages.send(
                sender.bukkit(),
                Keys.STATS_STREAK,
                Text.placeholder("streak", String.valueOf(record.streak())),
                Text.placeholder("best", String.valueOf(record.bestStreak())));
    }

    @FromConfig(value = "top", fallbackName = "top", description = "Show the leaderboard")
    @Permission("uxmhubpvp.top")
    public void top(
            Sender sender,
            @Arg(value = "board", optional = true, def = "kills") @SuggestUsing(BoardSuggestions.BOARD) String board,
            @Arg(value = "period", optional = true, def = "alltime") @SuggestUsing(BoardSuggestions.PERIOD)
                    String period) {
        Optional<BoardKind> kind = BoardKind.byWord(board.toLowerCase(Locale.ROOT));
        Optional<BoardPeriod> when = BoardPeriod.byWord(period.toLowerCase(Locale.ROOT));
        if (kind.isEmpty() || when.isEmpty()) {
            messages.send(
                    sender.bukkit(),
                    Keys.TOP_UNKNOWN,
                    Text.placeholder("board", board),
                    Text.placeholder("period", period));
            return;
        }
        List<Leaderboard.Row> rows = IntStream.rangeClosed(
                        1, settings.current().leaderboard().size())
                .mapToObj(place -> leaderboard.at(kind.get().board(), when.get(), place))
                .flatMap(Optional::stream)
                .toList();
        if (rows.isEmpty()) {
            messages.send(sender.bukkit(), Keys.TOP_EMPTY);
            return;
        }
        messages.send(
                sender.bukkit(),
                Keys.TOP_HEADER,
                Text.component("board", messages.render(sender.bukkit(), boardName(kind.get()))),
                Text.component("period", messages.render(sender.bukkit(), periodName(when.get()))));
        for (int place = 0; place < rows.size(); place++) {
            Leaderboard.Row row = rows.get(place);
            messages.send(
                    sender.bukkit(),
                    Keys.TOP_LINE,
                    Text.placeholder("rank", String.valueOf(place + 1)),
                    Text.placeholder("player", row.name()),
                    Text.placeholder("score", String.valueOf(row.score())));
        }
    }

    private static Keys boardName(BoardKind board) {
        return switch (board) {
            case KILLS -> Keys.BOARD_KILLS;
            case STREAK -> Keys.BOARD_STREAK;
        };
    }

    private static Keys periodName(BoardPeriod period) {
        return switch (period) {
            case ALLTIME -> Keys.PERIOD_ALLTIME;
            case MONTHLY -> Keys.PERIOD_MONTHLY;
            case WEEKLY -> Keys.PERIOD_WEEKLY;
            case DAILY -> Keys.PERIOD_DAILY;
        };
    }

    private @org.jspecify.annotations.Nullable OfflinePlayer subjectOf(
            Sender sender, @org.jspecify.annotations.Nullable String name) {
        if (name == null || name.isBlank()) {
            return sender.bukkit() instanceof Player self ? self : null;
        }
        OfflinePlayer named = server.getOfflinePlayerIfCached(name);
        if (named != null) {
            return named;
        }
        return server.getPlayerExact(name);
    }

    private Player player(Sender sender) {
        if (sender.bukkit() instanceof Player player) {
            return player;
        }
        throw new IllegalStateException(
                "a player-only command reached a " + sender.bukkit().getClass());
    }

    @FromConfig(
            value = "lang",
            fallbackName = "lang",
            description = "Say what language this player reads, and what else this server has")
    @Permission("uxmhubpvp.language")
    @PlayerOnly
    public void language(Sender sender) {
        Player player = languagePlayer(sender);
        messages.send(
                player,
                Keys.LANGUAGE_CURRENT,
                Text.placeholder("language", LanguageNames.of(messages.localeOf(player))));
        messages.send(player, Keys.LANGUAGE_CHOICES, Text.component("languages", availableLanguages(player)));
    }

    @FromConfig(
            value = "lang-set",
            fallbackName = "lang set",
            description = "Read this plugin in one language, whatever the client is set to")
    @Permission("uxmhubpvp.language")
    @PlayerOnly
    public void setLanguage(Sender sender, @Arg("language") @SuggestUsing(LanguageSuggestions.KEY) String language) {
        Player player = languagePlayer(sender);
        if (refusedBecauseForced(player)) {
            return;
        }
        Optional<Locale> wanted = languageChoices.parse(language);
        if (wanted.isEmpty()) {
            messages.send(
                    player,
                    Keys.LANGUAGE_UNKNOWN,
                    Text.placeholder("input", language),
                    Text.component("languages", availableLanguages(player)));
            return;
        }
        Locale locale = wanted.get();
        if (locale.equals(messages.localeOf(player))) {
            messages.send(player, Keys.LANGUAGE_ALREADY, Text.placeholder("language", LanguageNames.of(locale)));
            return;
        }
        languageChoices.choose(player.getUniqueId(), locale);
        messages.send(player, Keys.LANGUAGE_CHANGED, Text.placeholder("language", LanguageNames.of(locale)));
    }

    @FromConfig(
            value = "lang-reset",
            fallbackName = "lang reset",
            description = "Follow the client again, as a player who never chose anything does")
    @Permission("uxmhubpvp.language")
    @PlayerOnly
    public void resetLanguage(Sender sender) {
        Player player = languagePlayer(sender);
        if (refusedBecauseForced(player)) {
            return;
        }
        languageChoices.reset(player.getUniqueId());
        messages.send(player, Keys.LANGUAGE_RESET);
    }

    @FromConfig(
            value = "lang-set-player",
            fallbackName = "lang set-player",
            description = "Set the language another player reads")
    @Permission("uxmhubpvp.admin.language")
    public void setLanguageOf(
            Sender sender,
            @Arg("player") @SuggestUsing(PlayerNames.KEY) String name,
            @Arg("language") @SuggestUsing(LanguageSuggestions.KEY) String language) {
        anotherPlayer().set(sender.bukkit(), name, language);
    }

    @FromConfig(
            value = "lang-reset-player",
            fallbackName = "lang reset-player",
            description = "Clear the language another player chose")
    @Permission("uxmhubpvp.admin.language")
    public void resetLanguageOf(Sender sender, @Arg("player") @SuggestUsing(PlayerNames.KEY) String name) {
        anotherPlayer().reset(sender.bukkit(), name);
    }

    private LanguageOfAnotherPlayer anotherPlayer() {
        return new LanguageOfAnotherPlayer(
                messages, languageChoices, () -> languageSettings.get().forcedLocale());
    }

    private Component availableLanguages(Player player) {
        Component separator = messages.render(player, Keys.LANGUAGE_SEPARATOR);
        return Component.join(
                JoinConfiguration.separator(separator),
                languageChoices.available().stream()
                        .map(locale -> Component.text(LanguageNames.of(locale)))
                        .toList());
    }

    private boolean refusedBecauseForced(Player player) {
        Optional<Locale> forced = languageSettings.get().forcedLocale();
        if (forced.isEmpty()) {
            return false;
        }
        messages.send(player, Keys.LANGUAGE_FORCED, Text.placeholder("language", LanguageNames.of(forced.get())));
        return true;
    }

    private Player languagePlayer(Sender sender) {
        if (sender.bukkit() instanceof Player player) {
            return player;
        }
        throw new IllegalStateException(
                "a player-only command reached a " + sender.bukkit().getClass());
    }
}
