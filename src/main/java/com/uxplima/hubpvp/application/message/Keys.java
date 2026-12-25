package com.uxplima.hubpvp.application.message;

import com.uxplima.uxmlib.text.message.MessageKey;

public enum Keys implements MessageKey {
    ITEM_DESCRIPTION("item.description", " <icon>✎</icon> <info>Description "),
    ITEM_LEAVE_TITLE("item.leave.title", " <icon>◆</icon> <h:'Leave PvP'> "),
    ITEM_LEAVE_CRUMB("item.leave.crumb", "    <crumb>Arena "),
    ITEM_LEAVE_LINE_1("item.leave.line-1", "    <subtext>Step out of the fight. "),
    ITEM_LEAVE_LINE_2("item.leave.line-2", "    <subtext>Your lobby inventory comes back. "),
    ITEM_LEAVE_ACTION("item.leave.action", " <icon>→</icon> <cta>Click<subtext> to leave "),
    ITEM_JOIN_TITLE("item.join.title", " <icon>◆</icon> <h:'PvP'> "),
    ITEM_JOIN_CRUMB("item.join.crumb", "    <crumb>Lobby "),
    ITEM_JOIN_LINE_1("item.join.line-1", "    <subtext>Fight the other players in the lobby. "),
    ITEM_JOIN_LINE_2("item.join.line-2", "    <subtext>Nothing you carry is lost. "),
    ITEM_JOIN_ACTION("item.join.action", " <icon>→</icon> <cta>Click<subtext> to join the fight "),
    ITEM_BLADE("item.blade", "<h:'Lobby Blade'>"),
    LANGUAGE_CURRENT("language.current", "<tag:'PVP'> <body>You read this in <value><language><body>."),
    LANGUAGE_CHOICES("language.choices", "<tag:'PVP'> <body>You may read it in <value><languages><body>."),
    LANGUAGE_CHANGED("language.changed", "<tag:'PVP'> <body>You now read this in <value><language><body>."),
    LANGUAGE_ALREADY("language.already", "<tag:'PVP'> <body>You already read this in <value><language><body>."),
    LANGUAGE_RESET("language.reset", "<tag:'PVP'> <body>You no longer have a language of your own."),
    LANGUAGE_SEPARATOR("language.separator", "<dim>, "),
    LANGUAGE_UNKNOWN(
            "language.unknown",
            "<etag:'ERROR'> <body>This server has no <value><input><body>. It has <value><languages><body>."),
    LANGUAGE_FORCED(
            "language.forced",
            "<etag:'ERROR'> <body>This server reads one language, and it is <value><language><body>."),
    LANGUAGE_SET_PLAYER("language.set-player", "<tag:'PVP'> <value><player><body> now reads <value><language><body>."),
    LANGUAGE_SET_PLAYER_AWAY(
            "language.set-player-away",
            "<tag:'PVP'> <value><player><body> is away and reads <value><language><body> from their next join."),
    LANGUAGE_RESET_PLAYER(
            "language.reset-player", "<tag:'PVP'> <value><player><body> no longer has a language of their own."),
    LANGUAGE_RESET_PLAYER_AWAY(
            "language.reset-player-away",
            "<tag:'PVP'> <value><player><body> is away, and their language is cleared at their next join."),
    LANGUAGE_FORCED_ANYWAY(
            "language.forced-anyway",
            "<tag:'PVP'> <body>It is kept, and everyone reads <value><language><body> while that is forced."),
    LANGUAGE_UNKNOWN_PLAYER(
            "language.unknown-player", "<etag:'ERROR'> <body>Nobody called <value><input><body> has played here."),

    USAGE("admin.usage", "<tag:'PVP'> <body>Add <value>help<body> after this command to see everything it does."),
    VERSION("admin.version", "<tag:'PVP'> <body>uxmHubPvP <value><version>"),
    RELOADED("admin.reloaded", "<tag:'PVP'> <body>The configuration is loaded again, in <value><ms><body> ms."),
    RELOAD_FAILED("admin.reload-failed", "<etag:'ERROR'> <body>The reload failed. The console holds the reason."),

    UNKNOWN_PLAYER("error.unknown-player", "<etag:'ERROR'> <body>Nobody here is called <value><name><body>."),

    WARM_UP_ENTER("pvp.warm-up-enter", "<tag:'PVP'> <body>PvP starts in <value><seconds><body> seconds. Stand still."),
    WARM_UP_LEAVE("pvp.warm-up-leave", "<tag:'PVP'> <body>PvP stops in <value><seconds><body> seconds. Stand still."),
    WARM_UP_BAR_ENTER("pvp.warm-up-bar-enter", "<body>PvP starts in <value><time>"),
    WARM_UP_BAR_LEAVE("pvp.warm-up-bar-leave", "<body>PvP stops in <value><time>"),
    WARM_UP_CANCELLED("pvp.warm-up-cancelled", "<tag:'PVP'> <warn>The countdown stopped."),
    WARM_UP_MOVED("pvp.warm-up-moved", "<tag:'PVP'> <warn>You moved, so the countdown stopped."),
    PVP_ON("pvp.on", "<tag:'PVP'> <body>PvP is on. Your own items are safe until you leave."),
    PVP_OFF("pvp.off", "<tag:'PVP'> <body>PvP is off. Your own items are back."),
    PVP_STORE_FAILED(
            "pvp.store-failed",
            "<etag:'ERROR'> <body>Your items could not be put away, so PvP stayed off. You lost nothing."),
    PVP_RECOVERED(
            "pvp.recovered", "<tag:'PVP'> <body>The server stopped while you were fighting. Your items are back."),
    PVP_TARGET_NOT_IN("pvp.target-not-in", "<etag:'ERROR'> <body><value><name><body> does not have PvP on."),
    PVP_YOU_NOT_IN("pvp.you-not-in", "<etag:'ERROR'> <body>Turn PvP on before you fight."),

    COMBAT_TAGGED("combat.tagged", "<tag:'PVP'> <body>You are in a fight for <value><seconds><body> seconds."),
    COMMAND_BLOCKED(
            "combat.command-blocked",
            "<etag:'ERROR'> <body>Not while you are fighting. <value><seconds><body> seconds left."),

    KILL("reward.kill", "<tag:'PVP'> <body>You beat <value><victim><body>. Streak: <value><streak>"),
    KILL_COINS("reward.kill-coins", "<tag:'MONEY'> <body>You earned <money><caps><coins></caps><body>."),
    DEATH("reward.death", "<tag:'PVP'> <body><value><killer><body> beat you."),

    STATS_HEADER("stats.header", "<tag:'PVP'> <body>The record of <value><name>"),
    STATS_BODY(
            "stats.body",
            "<subtext>Kills <value><kills><subtext>, deaths <value><deaths><subtext>, ratio <value><ratio>"),
    STATS_STREAK("stats.streak", "<subtext>Streak <value><streak><subtext>, best <value><best>"),
    STATS_RESET("stats.reset", "<tag:'PVP'> <body><value><player><body> is off the record and every board."),
    STATS_UNKNOWN("stats.unknown", "<etag:'ERROR'> <body>Nobody called <value><player><body> has been here."),

    TOP_HEADER("top.header", "<tag:'PVP'> <body><board><subtext>, <period>"),
    TOP_LINE("top.line", "<crumb><rank><subtext> <value><player><subtext> with <value><score>"),
    TOP_EMPTY("top.empty", "<tag:'PVP'> <body>Nobody is on this board yet."),
    TOP_UNKNOWN("top.unknown", "<etag:'ERROR'> <body>There is no board <value><board> <period><body>."),
    BOARD_KILLS("board.kills", "The most kills"),
    BOARD_STREAK("board.streak", "The longest streaks"),
    PERIOD_ALLTIME("period.alltime", "all time"),
    PERIOD_MONTHLY("period.monthly", "this month"),
    PERIOD_WEEKLY("period.weekly", "this week"),
    PERIOD_DAILY("period.daily", "today"),
    PLACEHOLDER_NOBODY("placeholder.nobody", "Nobody"),
    PLACEHOLDER_NONE("placeholder.none", "-"),
    PLACEHOLDER_RESETS_DAYS("placeholder.resets.days", "<days>d <hours>h"),
    PLACEHOLDER_RESETS_HOURS("placeholder.resets.hours", "<hours>h <minutes>m"),
    PLACEHOLDER_RESETS_MINUTES("placeholder.resets.minutes", "<minutes>m"),

    DOCTOR_HEADER("admin.doctor.header", "<h:'How this plugin is'>"),
    DOCTOR_OK("admin.doctor.ok", "<good>ok<body>  <value><check><body>: <subtext><said>"),
    DOCTOR_WARN("admin.doctor.warn", "<warn>warn<body>  <value><check><body>: <subtext><said>"),
    DOCTOR_FAIL("admin.doctor.fail", "<bad>fail<body>  <value><check><body>: <subtext><said>"),
    DOCTOR_WELL("admin.doctor.well", "<tag:'PVP'> <body>Everything answered."),
    DOCTOR_UNWELL(
            "admin.doctor.unwell",
            "<etag:'ERROR'> <body>Something is wrong above. The console carries the whole of it."),
    DOCTOR_CHECK_STORAGE("admin.doctor.check.storage", "storage"),
    DOCTOR_CHECK_PLACEHOLDERS("admin.doctor.check.placeholders", "placeholders"),
    DOCTOR_STORAGE_ANSWERED("admin.doctor.storage.answered", "the database answered: <where>"),
    DOCTOR_STORAGE_SILENT(
            "admin.doctor.storage.silent", "the storage did not answer, so kills, deaths and streaks are not counted"),
    DOCTOR_PLACEHOLDERS_PUBLISHED("admin.doctor.placeholders.published", "published"),
    DOCTOR_PLACEHOLDERS_ABSENT(
            "admin.doctor.placeholders.absent",
            "PlaceholderAPI is not on this server, so our placeholders show nothing; the rest works");
    public static final String DOCTOR_CHECKS = "admin.doctor.check";

    private final String path;
    private final String defaultTemplate;

    Keys(String path, String defaultTemplate) {
        this.path = path;
        this.defaultTemplate = defaultTemplate;
    }

    @Override
    public String path() {
        return path;
    }

    @Override
    public String defaultTemplate() {
        return defaultTemplate;
    }
}
