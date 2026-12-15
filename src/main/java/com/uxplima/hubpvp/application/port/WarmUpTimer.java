package com.uxplima.hubpvp.application.port;

import java.time.Duration;
import java.util.UUID;

public interface WarmUpTimer {

    void start(UUID player, Duration duration, boolean entering, Runnable whenFinished);

    void cancel(UUID player);
}
