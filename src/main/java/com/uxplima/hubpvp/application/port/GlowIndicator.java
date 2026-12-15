package com.uxplima.hubpvp.application.port;

import java.util.UUID;

public interface GlowIndicator {

    void show(UUID player);

    void hide(UUID player);
}
