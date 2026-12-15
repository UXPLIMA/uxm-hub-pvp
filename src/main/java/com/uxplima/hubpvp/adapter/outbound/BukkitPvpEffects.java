package com.uxplima.hubpvp.adapter.outbound;

import java.util.Objects;
import java.util.UUID;

import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Server;
import org.bukkit.entity.Player;

import com.uxplima.hubpvp.application.port.PvpEffects;
import com.uxplima.uxmlib.particle.ParticleOptions;
import com.uxplima.uxmlib.particle.Particles;
import com.uxplima.uxmlib.scheduler.Scheduler;

public final class BukkitPvpEffects implements PvpEffects {

    private static final Particle FALLBACK_PARTICLE = Particle.CRIT;

    private final Server server;
    private final Scheduler scheduler;
    private final PluginSettings settings;

    public BukkitPvpEffects(Server server, Scheduler scheduler, PluginSettings settings) {
        this.server = Objects.requireNonNull(server, "server");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.settings = Objects.requireNonNull(settings, "settings");
    }

    @Override
    public void showHit(UUID victim) {
        Objects.requireNonNull(victim, "victim");
        PluginSettings.Effects effects = settings.current().effects();
        if (!effects.hitParticles()) {
            return;
        }
        Player player = server.getPlayer(victim);
        if (player == null) {
            return;
        }
        scheduler.entity(player, () -> {
            Player current = server.getPlayer(victim);
            if (current == null) {
                return;
            }
            Location standing = current.getLocation();
            if (standing == null || standing.getWorld() == null) {
                return;
            }
            Location where = standing.add(0.0d, 1.0d, 0.0d);
            Particles.spawn(
                    standing.getWorld(),
                    where,
                    ParticleOptions.parse(effects.hitParticle(), where).orElse(ParticleOptions.of(FALLBACK_PARTICLE)),
                    effects.hitParticleCount());
        });
    }
}
