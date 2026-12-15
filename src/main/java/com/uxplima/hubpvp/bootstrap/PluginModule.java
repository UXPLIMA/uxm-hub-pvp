package com.uxplima.hubpvp.bootstrap;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;

import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;

import com.uxplima.hubpvp.adapter.ValueNames;
import com.uxplima.hubpvp.adapter.inbound.command.AdminCommand;
import com.uxplima.hubpvp.adapter.inbound.command.BoardSuggestions;
import com.uxplima.hubpvp.adapter.inbound.command.LanguageSuggestions;
import com.uxplima.hubpvp.adapter.inbound.command.PvpCommand;
import com.uxplima.hubpvp.adapter.inbound.listener.CombatListener;
import com.uxplima.hubpvp.adapter.inbound.listener.CommandGuardListener;
import com.uxplima.hubpvp.adapter.inbound.listener.DeathListener;
import com.uxplima.hubpvp.adapter.inbound.listener.LanguageListener;
import com.uxplima.hubpvp.adapter.inbound.listener.MovementListener;
import com.uxplima.hubpvp.adapter.inbound.listener.SessionListener;
import com.uxplima.hubpvp.adapter.inbound.listener.ToggleItemListener;
import com.uxplima.hubpvp.adapter.outbound.BukkitPvpArena;
import com.uxplima.hubpvp.adapter.outbound.BukkitPvpEffects;
import com.uxplima.hubpvp.adapter.outbound.FlagGlowIndicator;
import com.uxplima.hubpvp.adapter.outbound.HubPvpBoardText;
import com.uxplima.hubpvp.adapter.outbound.HubPvpPlaceholders;
import com.uxplima.hubpvp.adapter.outbound.MessageFeedback;
import com.uxplima.hubpvp.adapter.outbound.PapiPlaceholders;
import com.uxplima.hubpvp.adapter.outbound.PluginHealth;
import com.uxplima.hubpvp.adapter.outbound.PluginSettings;
import com.uxplima.hubpvp.adapter.outbound.SchedulerWarmUpTimer;
import com.uxplima.hubpvp.adapter.outbound.SpecItems;
import com.uxplima.hubpvp.adapter.outbound.SqlInventoryVault;
import com.uxplima.hubpvp.adapter.outbound.SqlKnownPlayers;
import com.uxplima.hubpvp.adapter.outbound.SqlStatsRepository;
import com.uxplima.hubpvp.adapter.outbound.ToggleItemView;
import com.uxplima.hubpvp.adapter.outbound.ToggleItems;
import com.uxplima.hubpvp.adapter.outbound.WalletCoinPurse;
import com.uxplima.hubpvp.adapter.outbound.economy.HubPvpWallet;
import com.uxplima.hubpvp.adapter.outbound.economy.ServerCurrencies;
import com.uxplima.hubpvp.application.CombatTagging;
import com.uxplima.hubpvp.application.EnterPvp;
import com.uxplima.hubpvp.application.ErasePlayer;
import com.uxplima.hubpvp.application.HandsOff;
import com.uxplima.hubpvp.application.KillBoards;
import com.uxplima.hubpvp.application.LeavePvp;
import com.uxplima.hubpvp.application.PvpSessions;
import com.uxplima.hubpvp.application.RecordKill;
import com.uxplima.hubpvp.application.RecoverInventory;
import com.uxplima.hubpvp.application.TogglePvp;
import com.uxplima.hubpvp.application.message.Keys;
import com.uxplima.hubpvp.application.port.CoinPurse;
import com.uxplima.hubpvp.application.port.GlowIndicator;
import com.uxplima.hubpvp.application.port.PlayerFeedback;
import com.uxplima.hubpvp.application.port.PvpArena;
import com.uxplima.hubpvp.application.port.PvpEffects;
import com.uxplima.hubpvp.application.port.StatsRepository;
import com.uxplima.hubpvp.domain.BoardKind;
import com.uxplima.hubpvp.domain.LeaveReason;
import com.uxplima.hubpvp.domain.MoneyGrant;
import com.uxplima.uxmlib.board.BoardAnswers;
import com.uxplima.uxmlib.board.BoardPeriod;
import com.uxplima.uxmlib.board.BoardPresence;
import com.uxplima.uxmlib.board.BoardRecorder;
import com.uxplima.uxmlib.board.Leaderboard;
import com.uxplima.uxmlib.board.SqlBoardStore;
import com.uxplima.uxmlib.board.Standings;
import com.uxplima.uxmlib.command.annotation.AnnotatedCommands;
import com.uxplima.uxmlib.command.annotation.CommandLine;
import com.uxplima.uxmlib.command.annotation.CommandMessages;
import com.uxplima.uxmlib.command.annotation.ConfiguredCommands;
import com.uxplima.uxmlib.command.annotation.ParamResolvers;
import com.uxplima.uxmlib.command.annotation.annotations.FromConfig;
import com.uxplima.uxmlib.content.ContentHooks;
import com.uxplima.uxmlib.content.Operands;
import com.uxplima.uxmlib.hook.placeholder.PlaceholderExpansions;
import com.uxplima.uxmlib.hook.placeholder.PlaceholderRegistry;
import com.uxplima.uxmlib.item.HeldItemGuard;
import com.uxplima.uxmlib.packet.item.ItemViews;
import com.uxplima.uxmlib.scheduler.PaperScheduler;
import com.uxplima.uxmlib.scheduler.Scheduler;
import com.uxplima.uxmlib.storage.migration.MigrationResources;
import com.uxplima.uxmlib.storage.sql.Database;
import com.uxplima.uxmlib.storage.sql.StorageCopy;
import com.uxplima.uxmlib.storage.sql.StorageSettings;
import com.uxplima.uxmlib.storage.sync.DataSynchronizer;
import com.uxplima.uxmlib.storage.sync.DataSynchronizers;
import com.uxplima.uxmlib.text.language.FilePlayerLanguages;
import com.uxplima.uxmlib.text.language.LanguageChoices;
import com.uxplima.uxmlib.text.language.LanguageFileUpdates;
import com.uxplima.uxmlib.text.language.LanguageResolver;
import com.uxplima.uxmlib.text.language.LanguageServices;
import com.uxplima.uxmlib.text.language.Languages;
import com.uxplima.uxmlib.text.message.LocaleSource;
import com.uxplima.uxmlib.text.message.MessageCatalog;
import com.uxplima.uxmlib.text.message.MessageKey;
import com.uxplima.uxmlib.text.message.Messages;
import com.uxplima.uxmlib.text.style.Styler;
import com.uxplima.uxmlib.text.style.Theme;
import com.uxplima.uxmlib.text.style.ThemeFiles;
import org.jspecify.annotations.Nullable;
import org.spongepowered.configurate.ConfigurateException;

final class PluginModule {

    private static final String THEME_FOLDER = "uxmTheme";

    private boolean placeholdersPublished;

    private static final String MESSAGES = "messages";

    private static final String MIGRATIONS = "db/migration";

    private final JavaPlugin plugin;
    private final PluginSettings settings;

    private @Nullable Database database;
    private com.uxplima.uxmlib.storage.sql.@org.jspecify.annotations.Nullable StorageSettings storageOpened;

    private @Nullable DataSynchronizer sync;

    private @Nullable Runnable unpublish;

    private @Nullable Styler styler;

    private @Nullable Messages messages;

    private @Nullable FilePlayerLanguages store;

    private @Nullable LanguageResolver resolver;

    private @Nullable Languages languages;

    private com.uxplima.uxmlib.scheduler.@Nullable TaskHandle saveTask;

    private com.uxplima.uxmlib.scheduler.@Nullable TaskHandle boardTask;

    private static final java.time.Duration SAVE_PERIOD = java.time.Duration.ofMinutes(5L);

    private static final java.time.Duration LANGUAGE_WATCH = java.time.Duration.ofSeconds(1L);

    private @Nullable ItemViews itemViews;

    private @Nullable SchedulerWarmUpTimer warmUps;
    private @Nullable LeavePvp leavePvp;
    private @Nullable SqlInventoryVault vault;
    private @Nullable PvpSessions sessions;

    PluginModule(JavaPlugin plugin) {
        this.plugin = Objects.requireNonNull(plugin, "plugin");
        Path dataFolder = plugin.getDataFolder().toPath();
        extractDefaults(dataFolder);
        this.settings = new PluginSettings(dataFolder.resolve("config.conf"));
    }

    void wire() {
        Operands.readingSkills(ContentHooks.skillLevels(plugin.getServer()));
        Path dataFolder = plugin.getDataFolder().toPath();
        Scheduler scheduler = new PaperScheduler(plugin);
        this.languages = readLanguages();
        reportLanguageProblems();

        FilePlayerLanguages chosen =
                FilePlayerLanguages.loadedFrom(plugin.getDataFolder().toPath().resolve("languages.conf"));
        this.store = chosen;

        LanguageResolver languageResolver =
                new LanguageResolver(() -> settings.current().language(), chosen, LanguageServices::registered);
        this.resolver = languageResolver;
        LanguageChoices languageChoices = new LanguageChoices(
                this::foundLocales, languageResolver, settings.current().language());

        Messages messages = buildMessages(languageResolver);
        this.messages = messages;
        settings.afterReload(this::reloadMessages);

        Database openDatabase = openDatabase();
        this.database = openDatabase;
        DataSynchronizer sync = DataSynchronizers.forStore(
                settings.current().storage(),
                openDatabase,
                scheduler,
                settings.current().syncEvery());
        this.sync = sync;

        SpecItems specItems = new SpecItems(styler(), () -> messages, plugin.getSLF4JLogger());
        ToggleItems toggleItems = new ToggleItems(specItems, settings);

        PvpSessions pvpSessions = new PvpSessions();
        this.sessions = pvpSessions;
        CombatTagging combatTags = new CombatTagging(settings, Clock.systemUTC());

        HubPvpWallet wallet = buildWallet();
        PlayerFeedback feedback =
                new MessageFeedback(plugin.getServer(), scheduler, messages, settings, wallet, styler());
        PvpArena arena = new BukkitPvpArena(plugin.getServer(), scheduler, specItems, toggleItems, settings);
        GlowIndicator glow = new FlagGlowIndicator(plugin.getServer(), scheduler, settings);
        PvpEffects effects = new BukkitPvpEffects(plugin.getServer(), scheduler, settings);
        CoinPurse purse = new WalletCoinPurse(plugin.getServer(), wallet, plugin.getSLF4JLogger());
        reportUnpayableRewards(wallet);

        SchedulerWarmUpTimer timer = new SchedulerWarmUpTimer(scheduler, plugin.getServer(), messages, settings);
        this.warmUps = timer;

        SqlInventoryVault sqlVault = new SqlInventoryVault(
                openDatabase, settings.current().storage().table("inventory"), scheduler, plugin.getSLF4JLogger());
        this.vault = sqlVault;
        SqlStatsRepository sqlStats = new SqlStatsRepository(
                openDatabase, settings.current().storage().table("stats"), scheduler, plugin.getSLF4JLogger(), sync);
        StatsRepository stats = sqlStats;
        java.time.Clock boardClock = java.time.Clock.systemUTC();
        SqlBoardStore boardRepository = new SqlBoardStore(
                openDatabase,
                settings.current().storage().table("board"),
                settings.current().storage().table("name"),
                plugin.getLogger());
        Leaderboard board = new Leaderboard(
                boardRepository,
                java.util.Arrays.stream(BoardKind.values())
                        .map(BoardKind::board)
                        .toList(),
                this::nameOf,
                () -> settings.current().leaderboard(),
                boardClock);
        Standings standings = new Standings(boardRepository, board);
        BoardRecorder recorder = new BoardRecorder(boardRepository, board, standings, scheduler::async, boardClock);
        BoardPresence presence = new BoardPresence(standings, boardRepository);
        plugin.getServer().getPluginManager().registerEvents(presence, plugin);
        presence.loadOnline(plugin.getServer().getOnlinePlayers(), scheduler::async);

        EnterPvp enterPvp = new EnterPvp(arena, sqlVault, pvpSessions, glow, feedback);
        LeavePvp leave = new LeavePvp(arena, sqlVault, pvpSessions, glow, feedback, timer);
        this.leavePvp = leave;
        RecordKill recordKill = new RecordKill(stats, purse, feedback, settings, new KillBoards(recorder::add));
        RecoverInventory recoverInventory = new RecoverInventory(arena, sqlVault, pvpSessions, feedback);
        TogglePvp togglePvp = new TogglePvp(pvpSessions, timer, enterPvp, leave, feedback, settings);

        registerListeners(
                sqlVault,
                sqlStats,
                pvpSessions,
                combatTags,
                togglePvp,
                leave,
                recordKill,
                recoverInventory,
                toggleItems,
                effects,
                feedback,
                scheduler);
        registerCommands(
                dataFolder,
                scheduler,
                messages,
                togglePvp,
                stats,
                board,
                languageChoices,
                new ErasePlayer(
                        stats,
                        new SqlKnownPlayers(
                                openDatabase, settings.current().storage().table("name")),
                        boardRepository,
                        standings,
                        board));
        plugin.getServer().getPluginManager().registerEvents(new LanguageListener(languageResolver), plugin);
        this.saveTask = scheduler.asyncTimer(SAVE_PERIOD, SAVE_PERIOD, handle -> saveChoices());
        ItemViews views = new ItemViews(
                plugin, scheduler, new ToggleItemView(toggleItems, viewer -> languageOf(viewer), viewer -> {
                    Player online = plugin.getServer().getPlayer(viewer);
                    return online == null ? null : online.getName();
                }));
        views.followLanguage(holder -> messages.localeOf(holder).toLanguageTag(), LANGUAGE_WATCH);
        views.install();
        this.itemViews = views;
        this.boardTask = scheduler.asyncTimer(
                java.time.Duration.ZERO, settings.current().leaderboard().refresh(), handle -> board.refresh());
        registerPlaceholders(
                stats,
                pvpSessions,
                combatTags,
                new BoardAnswers(
                        board,
                        standings,
                        new HubPvpBoardText((key, reader, values) -> wordFor(
                                messages,
                                key,
                                reader == null ? null : plugin.getServer().getOfflinePlayer(reader),
                                values)),
                        () -> settings.current().leaderboard().emptyHead()));
    }

    private void registerListeners(
            SqlInventoryVault sqlVault,
            SqlStatsRepository sqlStats,
            PvpSessions pvpSessions,
            CombatTagging combatTags,
            TogglePvp togglePvp,
            LeavePvp leave,
            RecordKill recordKill,
            RecoverInventory recoverInventory,
            ToggleItems toggleItems,
            PvpEffects effects,
            PlayerFeedback feedback,
            Scheduler scheduler) {
        var events = plugin.getServer().getPluginManager();
        events.registerEvents(sqlVault, plugin);
        events.registerEvents(sqlStats, plugin);
        events.registerEvents(
                new SessionListener(leave, recoverInventory, recordKill, combatTags, toggleItems, settings), plugin);
        events.registerEvents(new ToggleItemListener(togglePvp, toggleItems), plugin);
        events.registerEvents(new HeldItemGuard(toggleItems::isToggle), plugin);
        events.registerEvents(new MovementListener(togglePvp), plugin);
        events.registerEvents(
                new CombatListener(
                        pvpSessions,
                        combatTags,
                        effects,
                        feedback,
                        new HandsOff(new PapiPlaceholders(plugin.getServer())),
                        settings),
                plugin);
        events.registerEvents(new CommandGuardListener(combatTags, feedback), plugin);
        events.registerEvents(
                new DeathListener(pvpSessions, leave, recordKill, combatTags, settings, scheduler, plugin.getServer()),
                plugin);
    }

    private void registerCommands(
            Path dataFolder,
            Scheduler scheduler,
            Messages messages,
            TogglePvp togglePvp,
            StatsRepository stats,
            Leaderboard board,
            LanguageChoices languageChoices,
            ErasePlayer erase) {
        ConfiguredCommands commands = ConfiguredCommands.load(dataFolder.resolve("commands.conf"));
        ParamResolvers resolvers = ParamResolvers.withDefaults()
                .messages(CommandMessages.fromCatalogue(messages))
                .replacer(FromConfig.class, commands.replacer())
                .suggestions(LanguageSuggestions.KEY, new LanguageSuggestions(languageChoices))
                .suggestions(
                        BoardSuggestions.BOARD,
                        new BoardSuggestions(() -> java.util.Arrays.stream(BoardKind.values())
                                .map(BoardKind::word)
                                .toList()))
                .suggestions(
                        BoardSuggestions.PERIOD,
                        new BoardSuggestions(() -> settings.current().leaderboard().periods().stream()
                                .sorted()
                                .map(BoardPeriod::word)
                                .toList()));

        if (commands.isEnabled(PvpCommand.KEY, "pvp")) {
            AnnotatedCommands.register(
                    plugin,
                    new PvpCommand(
                            togglePvp,
                            stats,
                            settings,
                            messages,
                            plugin.getServer(),
                            board,
                            languageChoices,
                            () -> settings.current().language()),
                    resolvers,
                    scheduler);
        }
        if (commands.isEnabled(AdminCommand.KEY, "uxmhubpvp")) {
            AnnotatedCommands.register(
                    plugin,
                    new AdminCommand(
                            settings,
                            messages,
                            plugin.getPluginMeta().getVersion(),
                            scheduler,
                            this::healthChecks,
                            erase),
                    resolvers,
                    scheduler);
        }
    }

    private void registerPlaceholders(
            StatsRepository stats, PvpSessions pvpSessions, CombatTagging combatTags, BoardAnswers boards) {
        this.unpublish = PlaceholderExpansions.registered(
                        HubPvpPlaceholders.IDENTIFIER,
                        new PlaceholderRegistry()
                                .fallback(new HubPvpPlaceholders(stats, pvpSessions, combatTags, boards)),
                        "UXPLIMA",
                        plugin.getPluginMeta().getVersion())
                .orElse(null);
        this.placeholdersPublished = unpublish != null;
    }

    private String nameOf(java.util.UUID player) {
        String name = plugin.getServer().getOfflinePlayer(player).getName();
        return name == null ? player.toString() : name;
    }

    private static String wordFor(
            Messages messages, Keys key, @Nullable OfflinePlayer viewer, java.util.Map<String, String> values) {
        Player online = viewer == null ? null : viewer.getPlayer();
        net.kyori.adventure.audience.Audience reader =
                online == null ? net.kyori.adventure.audience.Audience.empty() : online;
        net.kyori.adventure.text.minimessage.tag.resolver.TagResolver[] filled = values.entrySet().stream()
                .map(entry -> com.uxplima.uxmlib.text.Text.placeholder(entry.getKey(), entry.getValue()))
                .toArray(net.kyori.adventure.text.minimessage.tag.resolver.TagResolver[]::new);
        return net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer.plainText()
                .serialize(messages.render(reader, key, filled));
    }

    private java.util.List<com.uxplima.uxmlib.health.HealthCheck> healthChecks() {
        Database opened = this.database;
        com.uxplima.uxmlib.storage.sql.StorageSettings openedWith = this.storageOpened;
        return java.util.List.of(
                PluginHealth.storage(
                        () -> opened != null && opened.ping(),
                        () -> opened == null || openedWith == null ? "not open" : openedWith.describe(opened)),
                PluginHealth.placeholders(() -> placeholdersPublished));
    }

    private void takeThePlaceholdersDown() {
        if (unpublish != null) {
            unpublish.run();
            unpublish = null;
        }
    }

    void shutdown() {
        Operands.forgetEverything();
        takeThePlaceholdersDown();
        if (saveTask != null) {
            saveTask.cancel();
            saveTask = null;
        }
        if (boardTask != null) {
            boardTask.cancel();
            boardTask = null;
        }
        if (itemViews != null) {
            itemViews.uninstall();
            itemViews = null;
        }
        saveChoices();
        if (warmUps != null) {
            warmUps.close();
        }
        if (vault != null) {
            vault.drain();
        }
        emptyTheArena();
        if (sync != null) {
            sync.close();
            sync = null;
        }
        if (database != null) {
            database.close();
        }
    }

    private void emptyTheArena() {
        LeavePvp leave = leavePvp;
        SqlInventoryVault heldInventories = vault;
        PvpSessions open = sessions;
        if (leave == null || heldInventories == null || open == null) {
            return;
        }
        java.util.Set<UUID> everybody = new java.util.LinkedHashSet<>(heldInventories.holders());
        everybody.addAll(open.everybody());
        for (UUID player : everybody) {
            try {
                leave.run(player, LeaveReason.SHUTDOWN);
            } catch (RuntimeException restoreFailed) {
                plugin.getSLF4JLogger().error("Cannot return the inventory of {} on shutdown", player, restoreFailed);
            }
        }
    }

    private Database openDatabase() {
        StorageSettings storage = settings.current().storage();
        Database opened = storage.open(plugin.getDataFolder().toPath(), plugin.getName());
        this.storageOpened = storage;
        Consumer<Database> migrate = into -> storage.migrate(
                into, MigrationResources.loadRequired(getClass().getClassLoader(), MIGRATIONS), "inventory");
        StorageCopy.atStart(storage, plugin.getDataFolder().toPath(), migrate, opened);
        return opened;
    }

    private Styler styler() {
        if (styler == null) {
            styler = new Styler(loadTheme());
        }
        return styler;
    }

    private Theme loadTheme() {
        Path dataFolder = plugin.getDataFolder().toPath();
        try {
            return ThemeFiles.load(ThemeFiles.shared(dataFolder, THEME_FOLDER), ThemeFiles.own(dataFolder));
        } catch (ConfigurateException | IllegalArgumentException unreadableTheme) {
            plugin.getSLF4JLogger().warn("Cannot read theme.conf. The shipped palette is used.", unreadableTheme);
            return Theme.defaults();
        }
    }

    private Messages buildMessages(LocaleSource locales) {
        return new Messages(loadCatalog(), locales);
    }

    private Locale defaultLocale() {
        return settings.current().language().defaultLocale();
    }

    private void reloadMessages() {
        if (messages == null) {
            return;
        }
        styler().reload(loadTheme());
        this.languages = readLanguages();
        reportLanguageProblems();
        LanguageResolver current = resolver;
        messages.reload(
                loadCatalog(),
                current == null ? LocaleSource.ofDefault(defaultLocale()) : current,
                Map.of(),
                TagResolver.empty());
    }

    private Optional<Locale> languageOf(UUID viewer) {
        ItemViews views = itemViews;
        return views == null ? Optional.empty() : views.languageOf(viewer).map(Locale::forLanguageTag);
    }

    private Languages readLanguages() {
        return Languages.load(
                plugin.getDataFolder().toPath().resolve(MESSAGES),
                defaultLocale(),
                getClass().getClassLoader(),
                MESSAGES);
    }

    private void reportLanguageProblems() {
        Languages read = languages;
        if (read == null) {
            return;
        }
        for (String problem : read.problems()) {
            plugin.getSLF4JLogger().warn(problem);
        }
    }

    private MessageCatalog loadCatalog() {
        Languages read = languages;
        if (read == null) {
            read = readLanguages();
            this.languages = read;
        }
        return styler().style(read.catalog(), everyKey(), read.entries(), defaultLocale(), ValueNames::supplied);
    }

    private java.util.Set<Locale> foundLocales() {
        Languages read = languages;
        return read == null ? java.util.Set.of(defaultLocale()) : read.locales();
    }

    private void saveChoices() {
        FilePlayerLanguages open = store;
        if (open == null || !open.dirty()) {
            return;
        }
        try {
            open.save();
        } catch (RuntimeException unwritable) {
            plugin.getSLF4JLogger().warn("Cannot write the language store.", unwritable);
        }
    }

    private static List<MessageKey> everyKey() {
        List<MessageKey> keys = new ArrayList<>(List.of(Keys.values()));
        keys.addAll(List.of(CommandLine.values()));
        return keys;
    }

    private void mergeShippedConfig(Path dataFolder) {
        Path file = dataFolder.resolve("config.conf");
        if (!Files.isRegularFile(file)) {
            return;
        }
        try {
            if (PluginSettings.bringUpToDate(file, getClass().getClassLoader())) {
                plugin.getSLF4JLogger()
                        .info("config.conf has the keys this release adds. Nothing you wrote changed, and the"
                                + " file as it was is in backups/.");
            }
        } catch (RuntimeException unreadable) {
            plugin.getSLF4JLogger().warn("config.conf could not be brought up to date: {}", unreadable.getMessage());
        }
    }

    private void extractDefaults(Path dataFolder) {
        if (PluginSettings.moveKit(dataFolder.resolve("config.conf"))) {
            plugin.getSLF4JLogger().info("Moved the kit from config.conf to {}.", PluginSettings.KIT_FILE);
        }
        saveIfAbsent(dataFolder, "config.conf");
        saveIfAbsent(dataFolder, PluginSettings.KIT_FILE);
        mergeShippedConfig(dataFolder);
        saveIfAbsent(dataFolder, "commands.conf");
        saveSharedTheme(dataFolder);
        reportCorrectedLines(
                LanguageFileUpdates.bringUpToDate(getClass().getClassLoader(), MESSAGES, dataFolder.resolve(MESSAGES)));
    }

    private void saveSharedTheme(Path dataFolder) {
        Path shared = ThemeFiles.shared(dataFolder, THEME_FOLDER);
        if (Files.isRegularFile(shared)) {
            return;
        }
        try (InputStream shipped = plugin.getResource("theme.conf")) {
            if (shipped == null) {
                return;
            }
            Path folder = shared.getParent();
            if (folder != null) {
                Files.createDirectories(folder);
            }
            Files.copy(shipped, shared);
        } catch (IOException unwritable) {
            plugin.getSLF4JLogger()
                    .warn("Cannot write the theme to {}. The shipped palette is used.", shared, unwritable);
        }
    }

    private void saveIfAbsent(Path dataFolder, String resource) {
        if (Files.isRegularFile(dataFolder.resolve(resource))) {
            return;
        }
        plugin.saveResource(resource, false);
    }

    private HubPvpWallet buildWallet() {
        return new HubPvpWallet(ServerCurrencies.of(
                plugin.getName(), settings.current().economy().treasuryWait(), System.getLogger(plugin.getName())));
    }

    private void reportUnpayableRewards(HubPvpWallet wallet) {
        for (MoneyGrant grant : settings.current().rules().killMoney()) {
            wallet.problemWith(grant.backend())
                    .ifPresent(problem -> plugin.getSLF4JLogger().warn("The kill reward {}", problem));
        }
    }

    private void reportCorrectedLines(LanguageFileUpdates.Report report) {
        if (!report.updated().isEmpty()) {
            plugin.getSLF4JLogger()
                    .info(
                            "Corrected {} language lines nobody had changed: {}",
                            report.updated().size(),
                            report.updated());
        }
    }
}
