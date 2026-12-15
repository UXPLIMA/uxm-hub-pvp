package com.uxplima.hubpvp.application.port;

import java.util.Map;
import java.util.UUID;

import com.uxplima.uxmlib.text.message.MessageKey;

public interface PlayerFeedback {

    void tell(UUID player, MessageKey key);

    void tell(UUID player, MessageKey key, Map<String, String> placeholders);

    void fire(UUID player, Moment moment, Map<String, String> values);

    default void fire(UUID player, Moment moment) {
        fire(player, moment, Map.of());
    }
}
