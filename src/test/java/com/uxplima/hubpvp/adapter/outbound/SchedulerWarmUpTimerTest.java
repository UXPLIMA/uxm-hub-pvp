package com.uxplima.hubpvp.adapter.outbound;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

import org.bukkit.Server;
import org.bukkit.entity.Player;

import com.uxplima.uxmlib.scheduler.Scheduler;
import com.uxplima.uxmlib.scheduler.TaskHandle;
import com.uxplima.uxmlib.text.message.LocaleSource;
import com.uxplima.uxmlib.text.message.MessageCatalog;
import com.uxplima.uxmlib.text.message.Messages;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SchedulerWarmUpTimerTest {

    private final UUID id = UUID.randomUUID();
    private final Player player = proxy(Player.class, (method, args) -> switch (method) {
        case "getUniqueId" -> id;
        default -> null;
    });
    private boolean online = true;
    private final Server server = proxy(Server.class, (method, args) -> switch (method) {
        case "getPlayer" -> online && id.equals(args[0]) ? player : null;
        default -> null;
    });
    private @Nullable Consumer<TaskHandle> task;
    private final Scheduler scheduler = proxy(Scheduler.class, (method, args) -> {
        if (!method.equals("entityTimer")) {
            throw new UnsupportedOperationException(method);
        }
        @SuppressWarnings("unchecked")
        Consumer<TaskHandle> scheduled = (Consumer<TaskHandle>) args[3];
        task = scheduled;
        return new Handle();
    });

    @TempDir
    Path folder;

    private SchedulerWarmUpTimer timer() throws IOException {
        Path config = folder.resolve("config.conf");
        Files.writeString(config, "warm-up { show-action-bar = false }\n");
        Messages messages =
                new Messages(new MessageCatalog(Map.of(), Locale.ENGLISH), LocaleSource.ofDefault(Locale.ENGLISH));
        return new SchedulerWarmUpTimer(scheduler, server, messages, new PluginSettings(config));
    }

    private void runTask() {
        Consumer<TaskHandle> scheduled = task;
        assertThat(scheduled).isNotNull();
        if (scheduled != null) {
            scheduled.accept(new Handle());
        }
    }

    @Test
    void aFinishedCountdownIsLetGo() throws IOException {
        SchedulerWarmUpTimer timer = timer();
        AtomicBoolean finished = new AtomicBoolean();

        timer.start(id, Duration.ZERO, true, () -> finished.set(true));
        runTask();

        assertThat(finished).isTrue();
        assertThat(timer.isRunning(id)).isFalse();
    }

    @Test
    void aCountdownForAPlayerWhoLeftIsLetGo() throws IOException {
        SchedulerWarmUpTimer timer = timer();
        AtomicBoolean finished = new AtomicBoolean();

        timer.start(id, Duration.ofMinutes(1), true, () -> finished.set(true));
        online = false;
        runTask();

        assertThat(finished).isFalse();
        assertThat(timer.isRunning(id)).isFalse();
    }

    @Test
    void aCountdownStillTickingIsKeptUntilCancelled() throws IOException {
        SchedulerWarmUpTimer timer = timer();

        timer.start(id, Duration.ofMinutes(1), false, () -> {});
        runTask();
        assertThat(timer.isRunning(id)).isTrue();

        timer.cancel(id);
        assertThat(timer.isRunning(id)).isFalse();
    }

    private interface Answer {
        @Nullable Object answer(String method, @Nullable Object[] args);
    }

    private static <T> T proxy(Class<T> type, Answer answer) {
        return type.cast(Proxy.newProxyInstance(
                SchedulerWarmUpTimerTest.class.getClassLoader(), new Class<?>[] {type}, (self, method, args) -> {
                    return switch (method.getName()) {
                        case "hashCode" -> System.identityHashCode(self);
                        case "equals" -> self == args[0];
                        case "toString" -> type.getSimpleName();
                        default -> answer.answer(method.getName(), args == null ? new Object[0] : args);
                    };
                }));
    }

    private static final class Handle implements TaskHandle {
        private boolean cancelled;

        @Override
        public void cancel() {
            cancelled = true;
        }

        @Override
        public boolean isCancelled() {
            return cancelled;
        }
    }
}
