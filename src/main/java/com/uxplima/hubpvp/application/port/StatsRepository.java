package com.uxplima.hubpvp.application.port;

import java.util.List;
import java.util.UUID;

import com.uxplima.hubpvp.domain.PvpStats;

public interface StatsRepository {

    PvpStats find(UUID player);

    void save(PvpStats stats);

    List<PvpStats> top(int limit);

    void erase(UUID player);
}
