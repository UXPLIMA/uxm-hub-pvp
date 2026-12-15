package com.uxplima.hubpvp.adapter.outbound;

import java.time.Duration;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;

import org.bukkit.Server;
import org.bukkit.entity.Player;

import net.kyori.adventure.text.Component;

import com.uxplima.hubpvp.application.message.Keys;
import com.uxplima.hubpvp.application.port.WarmUpTimer;
import com.uxplima.uxmlib.scheduler.Scheduler;
import com.uxplima.uxmlib.scheduler.TaskHandle;
import com.uxplima.uxmlib.text.Text;
import com.uxplima.uxmlib.text.message.Messages;
import org.jspecify.annotations.Nullable;

public final class SchedulerWarmUpTimer implements WarmUpTimer {

    private static final Duration DRAW_PERIOD = Duration.ofSeconds(1L);

    private final Scheduler scheduler;
    private final Server server;
    private final Messages messages;
    private final PluginSettings settings;
    private final Map<UUID, TaskHandle> running = new ConcurrentHashMap<>();

    public SchedulerWarmUpTimer(Scheduler scheduler, Server server, Messages messages, PluginSettings settings) {
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.server = Objects.requireNonNull(server, "server");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.settings = Objects.requireNonNull(settings, "settings");
    }

    @Override
    public void start(UUID player, Duration duration, boolean entering, Runnable whenFinished) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(duration, "duration");
        Objects.requireNonNull(whenFinished, "whenFinished");
        cancel(player);

        Player online = server.getPlayer(player);
        if (online == null) {
            return;
        }
        boolean drawBar = settings.current().showWarmUpBar();
        long deadline = System.nanoTime() + duration.toNanos();

        AtomicReference<@Nullable TaskHandle> self = new AtomicReference<>();
        TaskHandle handle = scheduler.entityTimer(online, Duration.ZERO, DRAW_PERIOD, task -> {
            Player current = server.getPlayer(player);
            if (current == null) {
                task.cancel();
                forget(player, self.get());
                return;
            }
            long leftNanos = deadline - System.nanoTime();
            if (leftNanos <= 0L) {
                task.cancel();
                forget(player, self.get());
                clearBar(current, drawBar);
                whenFinished.run();
                return;
            }
            if (drawBar) {
                current.sendActionBar(bar(current, entering, Duration.ofNanos(leftNanos)));
            }
        });
        self.set(handle);
        running.put(player, handle);
    }

    public boolean isRunning(UUID player) {
        Objects.requireNonNull(player, "player");
        return running.containsKey(player);
    }

    @Override
    public void cancel(UUID player) {
        Objects.requireNonNull(player, "player");
        TaskHandle handle = running.remove(player);
        if (handle == null) {
            return;
        }
        handle.cancel();
        Player online = server.getPlayer(player);
        if (online != null) {
            clearBar(online, settings.current().showWarmUpBar());
        }
    }

    private void forget(UUID player, @Nullable TaskHandle handle) {
        if (handle != null) {
            running.remove(player, handle);
        }
    }

    public void close() {
        for (UUID player : Map.copyOf(running).keySet()) {
            cancel(player);
        }
    }

    private Component bar(Player player, boolean entering, Duration left) {
        long seconds = (left.toMillis() + 999L) / 1_000L;
        return messages.render(
                player,
                entering ? Keys.WARM_UP_BAR_ENTER : Keys.WARM_UP_BAR_LEAVE,
                Text.placeholder("time", String.valueOf(seconds)));
    }

    private static void clearBar(Player player, boolean drawBar) {
        if (drawBar) {
            player.sendActionBar(Component.empty());
        }
    }
}
