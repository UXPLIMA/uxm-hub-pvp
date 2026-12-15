package com.uxplima.hubpvp.adapter.outbound;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import com.uxplima.hubpvp.application.port.StatsRepository;
import com.uxplima.hubpvp.domain.PvpStats;
import com.uxplima.uxmlib.scheduler.Scheduler;
import com.uxplima.uxmlib.storage.sql.Database;
import com.uxplima.uxmlib.storage.sql.StatementBinder;
import com.uxplima.uxmlib.storage.sync.DataSynchronizer;
import org.slf4j.Logger;

public final class SqlStatsRepository implements StatsRepository, Listener {

    private final String table;
    private final String selectSql;
    private final String topSql;
    private final String deleteSql;
    private static final List<String> COLUMNS = List.of("player_id", "kills", "deaths", "streak", "best_streak");

    private final Database database;
    private final Scheduler scheduler;
    private final Logger logger;
    private final Map<UUID, PvpStats> loaded = new ConcurrentHashMap<>();

    private final Set<UUID> here = ConcurrentHashMap.newKeySet();

    private final DataSynchronizer sync;

    static final String CHANNEL = "uxmhubpvp:stats";

    public SqlStatsRepository(
            Database database, String table, Scheduler scheduler, Logger logger, DataSynchronizer sync) {
        this.table = Objects.requireNonNull(table, "table");
        this.selectSql = "SELECT kills, deaths, streak, best_streak FROM " + table + " WHERE player_id = ?";
        this.topSql = "SELECT player_id, kills, deaths, streak, best_streak FROM " + table
                + " ORDER BY kills DESC, deaths ASC LIMIT ?";
        this.deleteSql = "DELETE FROM " + table + " WHERE player_id = ?";
        this.database = Objects.requireNonNull(database, "database");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.logger = Objects.requireNonNull(logger, "logger");
        this.sync = Objects.requireNonNull(sync, "sync");
        sync.subscribe(CHANNEL, this::heard);
    }

    @Override
    public PvpStats find(UUID player) {
        Objects.requireNonNull(player, "player");
        return loaded.computeIfAbsent(player, PvpStats::empty);
    }

    @Override
    public void save(PvpStats stats) {
        Objects.requireNonNull(stats, "stats");
        loaded.put(stats.owner(), stats);
        scheduler.async(() -> {
            try {
                write(stats);
            } catch (RuntimeException writeFailed) {
                logger.warn("Cannot store the PvP record of {}", stats.owner(), writeFailed);
                return;
            }
            tell(stats.owner());
        });
    }

    @Override
    public List<PvpStats> top(int limit) {
        if (limit < 1) {
            throw new IllegalArgumentException("a top list needs at least one row, got: " + limit);
        }
        return database.transaction(sql ->
                sql.query(topSql, statement -> statement.setInt(1, limit), SqlStatsRepository::toStatsWithOwner));
    }

    @Override
    public void erase(UUID player) {
        Objects.requireNonNull(player, "player");
        database.inTransaction(sql -> sql.update(deleteSql, statement -> statement.setString(1, player.toString())));
        loaded.computeIfPresent(player, (id, held) -> PvpStats.empty(id));
        tell(player);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPreLogin(AsyncPlayerPreLoginEvent event) {
        if (event.getLoginResult() != AsyncPlayerPreLoginEvent.Result.ALLOWED) {
            return;
        }
        UUID player = event.getUniqueId();
        here.add(player);
        try {
            read(player).ifPresent(stats -> loaded.put(player, stats));
        } catch (RuntimeException readFailed) {
            logger.warn("Cannot read the PvP record of {}; they start this session at zero", player, readFailed);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuit(PlayerQuitEvent event) {
        UUID player = event.getPlayer().getUniqueId();
        here.remove(player);
        loaded.remove(player);
    }

    private void tell(UUID player) {
        try {
            sync.publish(CHANNEL, player.toString());
        } catch (RuntimeException notTold) {
            logger.warn("Cannot tell the network that the PvP record of {} changed", player, notTold);
        }
    }

    private void heard(String message) {
        UUID player = UUID.fromString(message);
        if (!here.contains(player)) {
            return;
        }
        Optional<PvpStats> fresh = read(player);
        loaded.compute(player, (ignored, held) -> here.contains(player) ? fresh.orElse(null) : null);
    }

    private Optional<PvpStats> read(UUID player) {
        return database.transaction(sql -> sql.queryFirst(
                selectSql, statement -> statement.setString(1, player.toString()), row -> toStats(player, row)));
    }

    private void write(PvpStats stats) {
        String upsert = database.dialect().upsert(table, "player_id", COLUMNS);
        StatementBinder binder = statement -> {
            statement.setString(1, stats.owner().toString());
            statement.setInt(2, stats.kills());
            statement.setInt(3, stats.deaths());
            statement.setInt(4, stats.streak());
            statement.setInt(5, stats.bestStreak());
        };
        database.inTransaction(sql -> sql.update(upsert, binder));
    }

    private static PvpStats toStats(UUID owner, ResultSet row) throws SQLException {
        int streak = row.getInt("streak");
        int best = row.getInt("best_streak");
        return new PvpStats(owner, row.getInt("kills"), row.getInt("deaths"), streak, Math.max(streak, best));
    }

    private static PvpStats toStatsWithOwner(ResultSet row) throws SQLException {
        return toStats(UUID.fromString(row.getString("player_id")), row);
    }
}
