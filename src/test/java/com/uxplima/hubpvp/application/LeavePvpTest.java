package com.uxplima.hubpvp.application;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import com.uxplima.hubpvp.application.port.GlowIndicator;
import com.uxplima.hubpvp.application.port.InventoryVault;
import com.uxplima.hubpvp.application.port.Moment;
import com.uxplima.hubpvp.application.port.PlayerFeedback;
import com.uxplima.hubpvp.application.port.PvpArena;
import com.uxplima.hubpvp.application.port.WarmUpTimer;
import com.uxplima.hubpvp.domain.Anchor;
import com.uxplima.hubpvp.domain.LeaveReason;
import com.uxplima.hubpvp.domain.PvpState;
import com.uxplima.hubpvp.domain.SavedInventory;
import com.uxplima.hubpvp.domain.WarmUpDirection;
import com.uxplima.uxmlib.text.message.MessageKey;
import org.junit.jupiter.api.Test;

class LeavePvpTest {

    private final UUID player = UUID.randomUUID();
    private final PvpSessions sessions = new PvpSessions();
    private final Timers timers = new Timers();
    private final LeavePvp leave =
            new LeavePvp(new NoArena(), new EmptyVault(), sessions, new NoGlow(), new Silent(), timers);

    @Test
    void aPlayerWhoQuitsDuringTheCountdownIntoTheArenaHasItStopped() {
        sessions.beginWarmUp(player, WarmUpDirection.ENABLING, new Anchor("world", 0, 64, 0));

        assertThat(leave.run(player, LeaveReason.QUIT)).isEmpty();

        assertThat(timers.cancelled).containsExactly(player);
        assertThat(sessions.stateOf(player)).isEqualTo(PvpState.Off.instance());
    }

    @Test
    void aPlayerWhoWasNeverInTheArenaIsLeftAlone() {
        assertThat(leave.run(player, LeaveReason.QUIT)).isEmpty();

        assertThat(timers.cancelled).isEmpty();
    }

    @Test
    void aFighterWhoQuitsLeavesAndHasTheirCountdownStopped() {
        sessions.markOn(player);

        assertThat(leave.run(player, LeaveReason.QUIT)).isPresent();

        assertThat(timers.cancelled).containsExactly(player);
        assertThat(sessions.isFighting(player)).isFalse();
    }

    private static final class Timers implements WarmUpTimer {
        final List<UUID> cancelled = new ArrayList<>();

        @Override
        public void start(UUID player, Duration duration, boolean entering, Runnable whenFinished) {}

        @Override
        public void cancel(UUID player) {
            cancelled.add(player);
        }
    }

    private static final class NoArena implements PvpArena {
        @Override
        public CompletableFuture<SavedInventory> takeInventory(UUID player) {
            return new CompletableFuture<>();
        }

        @Override
        public void giveKit(UUID player) {}

        @Override
        public CompletableFuture<Void> returnInventory(UUID player, SavedInventory saved) {
            return CompletableFuture.completedFuture(null);
        }
    }

    private static final class EmptyVault implements InventoryVault {
        @Override
        public CompletableFuture<Void> store(UUID player, SavedInventory inventory) {
            return CompletableFuture.completedFuture(null);
        }

        @Override
        public Optional<SavedInventory> find(UUID player) {
            return Optional.empty();
        }

        @Override
        public void forget(UUID player) {}

        @Override
        public Collection<UUID> holders() {
            return List.of();
        }
    }

    private static final class NoGlow implements GlowIndicator {
        @Override
        public void show(UUID player) {}

        @Override
        public void hide(UUID player) {}
    }

    private static final class Silent implements PlayerFeedback {
        @Override
        public void tell(UUID player, MessageKey key) {}

        @Override
        public void tell(UUID player, MessageKey key, Map<String, String> placeholders) {}

        @Override
        public void fire(UUID player, Moment moment, Map<String, String> values) {}
    }
}
