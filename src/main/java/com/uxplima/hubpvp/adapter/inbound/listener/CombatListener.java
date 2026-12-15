package com.uxplima.hubpvp.adapter.inbound.listener;

import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import com.uxplima.hubpvp.adapter.outbound.PluginSettings;
import com.uxplima.hubpvp.application.CombatTagging;
import com.uxplima.hubpvp.application.HandsOff;
import com.uxplima.hubpvp.application.PvpSessions;
import com.uxplima.hubpvp.application.message.Keys;
import com.uxplima.hubpvp.application.port.Moment;
import com.uxplima.hubpvp.application.port.PlayerFeedback;
import com.uxplima.hubpvp.application.port.PvpEffects;
import org.jspecify.annotations.Nullable;

public final class CombatListener implements Listener {

    private static final long REFUSAL_QUIET_NANOS = 3_000_000_000L;

    private final PvpSessions sessions;
    private final CombatTagging tags;
    private final PvpEffects effects;
    private final PlayerFeedback feedback;
    private final HandsOff handsOff;
    private final PluginSettings settings;
    private final Map<UUID, Long> lastRefusal = new ConcurrentHashMap<>();

    public CombatListener(
            PvpSessions sessions,
            CombatTagging tags,
            PvpEffects effects,
            PlayerFeedback feedback,
            HandsOff handsOff,
            PluginSettings settings) {
        this.sessions = Objects.requireNonNull(sessions, "sessions");
        this.tags = Objects.requireNonNull(tags, "tags");
        this.effects = Objects.requireNonNull(effects, "effects");
        this.feedback = Objects.requireNonNull(feedback, "feedback");
        this.handsOff = Objects.requireNonNull(handsOff, "handsOff");
        this.settings = Objects.requireNonNull(settings, "settings");
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onDamage(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player victim)) {
            return;
        }
        Player attacker = attackerOf(event.getDamager());
        if (attacker == null || attacker.getUniqueId().equals(victim.getUniqueId())) {
            return;
        }

        if (handsOff.covers(
                attacker.getUniqueId(),
                victim.getUniqueId(),
                settings.current().rules().handsOffWhen())) {
            return;
        }

        boolean attackerIn = sessions.isFighting(attacker.getUniqueId());
        boolean victimIn = sessions.isFighting(victim.getUniqueId());

        if (settings.current().onlyFightersMayFight() && !(attackerIn && victimIn)) {
            event.setCancelled(true);
            refuse(attacker, victim, attackerIn);
            return;
        }
        for (java.util.UUID marked : tags.mark(attacker.getUniqueId(), victim.getUniqueId())) {
            feedback.fire(
                    marked,
                    Moment.COMBAT_TAGGED,
                    java.util.Map.of(
                            "seconds",
                            String.valueOf(Math.max(1L, tags.remaining(marked).toSeconds()))));
        }
        effects.showHit(victim.getUniqueId());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuit(PlayerQuitEvent event) {
        lastRefusal.remove(event.getPlayer().getUniqueId());
    }

    private void refuse(Player attacker, Player victim, boolean attackerIn) {
        long now = System.nanoTime();
        Long last = lastRefusal.get(attacker.getUniqueId());
        if (last != null && now - last < REFUSAL_QUIET_NANOS) {
            return;
        }
        lastRefusal.put(attacker.getUniqueId(), now);

        if (!attackerIn) {
            feedback.tell(attacker.getUniqueId(), Keys.PVP_YOU_NOT_IN);
            return;
        }
        feedback.tell(attacker.getUniqueId(), Keys.PVP_TARGET_NOT_IN, Map.of("name", victim.getName()));
    }

    private static @Nullable Player attackerOf(Entity damager) {
        if (damager instanceof Player direct) {
            return direct;
        }
        if (damager instanceof Projectile projectile && projectile.getShooter() instanceof Player shooter) {
            return shooter;
        }
        return null;
    }
}
