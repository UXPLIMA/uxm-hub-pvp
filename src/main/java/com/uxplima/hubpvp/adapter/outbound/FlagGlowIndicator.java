package com.uxplima.hubpvp.adapter.outbound;

import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

import org.bukkit.Server;
import org.bukkit.entity.Player;

import com.uxplima.hubpvp.application.port.GlowIndicator;
import com.uxplima.uxmlib.scheduler.Scheduler;

public final class FlagGlowIndicator implements GlowIndicator {

    private final Server server;
    private final Scheduler scheduler;
    private final PluginSettings settings;
    private final Set<UUID> lit = ConcurrentHashMap.newKeySet();

    public FlagGlowIndicator(Server server, Scheduler scheduler, PluginSettings settings) {
        this.server = Objects.requireNonNull(server, "server");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.settings = Objects.requireNonNull(settings, "settings");
    }

    @Override
    public void show(UUID player) {
        Objects.requireNonNull(player, "player");
        if (!settings.current().effects().glow()) {
            return;
        }
        withPlayer(player, current -> {
            if (current.isGlowing()) {
                return;
            }
            current.setGlowing(true);
            lit.add(player);
        });
    }

    @Override
    public void hide(UUID player) {
        Objects.requireNonNull(player, "player");
        if (!lit.remove(player)) {
            return;
        }
        withPlayer(player, current -> current.setGlowing(false));
    }

    private void withPlayer(UUID playerId, Consumer<Player> action) {
        Player player = server.getPlayer(playerId);
        if (player == null) {
            return;
        }
        scheduler.entity(player, () -> {
            Player current = server.getPlayer(playerId);
            if (current != null) {
                action.accept(current);
            }
        });
    }
}
