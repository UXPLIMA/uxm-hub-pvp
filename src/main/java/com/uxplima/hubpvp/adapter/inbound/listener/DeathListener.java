package com.uxplima.hubpvp.adapter.inbound.listener;

import java.time.Duration;
import java.util.Objects;

import org.bukkit.Location;
import org.bukkit.Server;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerRespawnEvent;

import com.uxplima.hubpvp.adapter.outbound.PluginSettings;
import com.uxplima.hubpvp.application.CombatTagging;
import com.uxplima.hubpvp.application.LeavePvp;
import com.uxplima.hubpvp.application.PvpSessions;
import com.uxplima.hubpvp.application.RecordKill;
import com.uxplima.hubpvp.domain.LeaveReason;
import com.uxplima.uxmlib.scheduler.Scheduler;
import org.jspecify.annotations.Nullable;

public final class DeathListener implements Listener {

    private static final Duration NEXT_TICK = Duration.ofMillis(50L);

    private final PvpSessions sessions;
    private final LeavePvp leavePvp;
    private final RecordKill recordKill;
    private final CombatTagging tags;
    private final PluginSettings settings;
    private final Scheduler scheduler;
    private final Server server;

    public DeathListener(
            PvpSessions sessions,
            LeavePvp leavePvp,
            RecordKill recordKill,
            CombatTagging tags,
            PluginSettings settings,
            Scheduler scheduler,
            Server server) {
        this.sessions = Objects.requireNonNull(sessions, "sessions");
        this.leavePvp = Objects.requireNonNull(leavePvp, "leavePvp");
        this.recordKill = Objects.requireNonNull(recordKill, "recordKill");
        this.tags = Objects.requireNonNull(tags, "tags");
        this.settings = Objects.requireNonNull(settings, "settings");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.server = Objects.requireNonNull(server, "server");
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onDeath(PlayerDeathEvent event) {
        Player victim = event.getPlayer();
        if (!sessions.isFighting(victim.getUniqueId())) {
            return;
        }
        event.setKeepInventory(true);
        event.getDrops().clear();
        event.setKeepLevel(true);
        event.setShouldDropExperience(false);

        score(victim);

        tags.clear(victim.getUniqueId());
        if (settings.current().respawn().instant()) {
            scheduler.entityLater(victim, NEXT_TICK, () -> respawn(victim));
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();
        if (leavePvp.run(player.getUniqueId(), LeaveReason.DEATH).isEmpty()) {
            return;
        }
        Location spawn = arenaSpawn();
        if (spawn != null) {
            event.setRespawnLocation(spawn);
        }
    }

    private void score(Player victim) {
        Player killer = victim.getKiller();
        if (killer == null || killer.getUniqueId().equals(victim.getUniqueId())) {
            recordKill.death(victim.getUniqueId());
            return;
        }
        recordKill.run(killer.getUniqueId(), killer.getName(), victim.getUniqueId(), victim.getName());
        tags.clear(killer.getUniqueId());
    }

    private void respawn(Player victim) {
        Player current = server.getPlayer(victim.getUniqueId());
        if (current != null && current.isDead()) {
            current.spigot().respawn();
        }
    }

    private @Nullable Location arenaSpawn() {
        PluginSettings.Respawn respawn = settings.current().respawn();
        if (respawn.spawn().isEmpty()) {
            return null;
        }
        PluginSettings.SpawnPoint point = respawn.spawn().get();
        World world = server.getWorld(point.world());
        if (world == null) {
            return null;
        }
        return new Location(world, point.x(), point.y(), point.z(), point.yaw(), point.pitch());
    }
}
