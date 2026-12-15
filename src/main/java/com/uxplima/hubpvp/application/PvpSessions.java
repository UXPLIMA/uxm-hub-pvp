package com.uxplima.hubpvp.application;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import com.uxplima.hubpvp.domain.Anchor;
import com.uxplima.hubpvp.domain.PvpState;
import com.uxplima.hubpvp.domain.WarmUpDirection;

public final class PvpSessions {

    private final Map<UUID, PvpState> states = new ConcurrentHashMap<>();

    public PvpState stateOf(UUID player) {
        return states.getOrDefault(player, PvpState.Off.instance());
    }

    public boolean isFighting(UUID player) {
        return stateOf(player).isFighting();
    }

    public void beginWarmUp(UUID player, WarmUpDirection direction, Anchor anchor) {
        states.put(player, new PvpState.WarmingUp(direction, anchor));
    }

    public void markOn(UUID player) {
        states.put(player, PvpState.On.instance());
    }

    public void markOff(UUID player) {
        states.remove(player);
    }

    public Set<UUID> everybody() {
        return Set.copyOf(states.keySet());
    }
}
