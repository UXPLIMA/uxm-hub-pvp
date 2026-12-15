package com.uxplima.hubpvp.adapter.outbound;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;

import com.uxplima.hubpvp.application.port.InventoryVault;
import com.uxplima.hubpvp.domain.SavedInventory;
import com.uxplima.uxmlib.scheduler.Scheduler;
import com.uxplima.uxmlib.storage.sql.Database;
import com.uxplima.uxmlib.storage.sql.StatementBinder;
import org.slf4j.Logger;

public final class SqlInventoryVault implements InventoryVault, Listener {

    private final String table;
    private final String selectSql;
    private final String deleteSql;
    private static final List<String> COLUMNS = List.of("player_id", "items", "held_slot", "stored_at");

    private final Database database;
    private final Scheduler scheduler;
    private final Logger logger;
    private final Map<UUID, SavedInventory> held = new ConcurrentHashMap<>();
    private volatile boolean draining;

    public SqlInventoryVault(Database database, String table, Scheduler scheduler, Logger logger) {
        this.table = Objects.requireNonNull(table, "table");
        this.selectSql = "SELECT items, held_slot FROM " + table + " WHERE player_id = ?";
        this.deleteSql = "DELETE FROM " + table + " WHERE player_id = ?";
        this.database = Objects.requireNonNull(database, "database");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.logger = Objects.requireNonNull(logger, "logger");
    }

    @Override
    public CompletableFuture<Void> store(UUID player, SavedInventory inventory) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(inventory, "inventory");

        held.put(player, inventory);
        CompletableFuture<Void> written = new CompletableFuture<>();
        scheduler.async(() -> {
            try {
                write(player, inventory);
                written.complete(null);
            } catch (RuntimeException writeFailed) {
                held.remove(player, inventory);
                logger.error("Cannot store the inventory of {}; PvP was refused", player, writeFailed);
                written.completeExceptionally(writeFailed);
            }
        });
        return written;
    }

    @Override
    public Optional<SavedInventory> find(UUID player) {
        Objects.requireNonNull(player, "player");
        return Optional.ofNullable(held.get(player));
    }

    @Override
    public void forget(UUID player) {
        Objects.requireNonNull(player, "player");
        held.remove(player);
        if (draining) {
            delete(player);
            return;
        }
        scheduler.async(() -> delete(player));
    }

    public void drain() {
        this.draining = true;
    }

    private void delete(UUID player) {
        try {
            database.inTransaction(sql -> sql.update(deleteSql, bind(player)));
        } catch (RuntimeException deleteFailed) {
            logger.error("Cannot drop the stored inventory of {}; delete the row by hand", player, deleteFailed);
        }
    }

    @Override
    public Collection<UUID> holders() {
        return Set.copyOf(held.keySet());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPreLogin(AsyncPlayerPreLoginEvent event) {
        if (event.getLoginResult() != AsyncPlayerPreLoginEvent.Result.ALLOWED) {
            return;
        }
        UUID player = event.getUniqueId();
        try {
            read(player).ifPresent(saved -> held.put(player, saved));
        } catch (RuntimeException readFailed) {
            logger.error("Cannot read the stored inventory of {}; it stays in the database", player, readFailed);
        }
    }

    private Optional<SavedInventory> read(UUID player) {
        return database.transaction(sql -> sql.queryFirst(selectSql, bind(player), SqlInventoryVault::toInventory));
    }

    private void write(UUID player, SavedInventory inventory) {
        String upsert = database.dialect().upsert(table, "player_id", COLUMNS);
        StatementBinder binder = statement -> {
            statement.setString(1, player.toString());
            statement.setString(2, inventory.items());
            statement.setInt(3, inventory.heldSlot());
            statement.setLong(4, System.currentTimeMillis());
        };
        database.inTransaction(sql -> sql.update(upsert, binder));
    }

    private static SavedInventory toInventory(ResultSet row) throws SQLException {
        return new SavedInventory(row.getString("items"), row.getInt("held_slot"));
    }

    private static StatementBinder bind(UUID player) {
        return statement -> statement.setString(1, player.toString());
    }
}
