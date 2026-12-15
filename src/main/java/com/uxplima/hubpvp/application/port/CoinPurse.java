package com.uxplima.hubpvp.application.port;

import java.util.List;
import java.util.UUID;

import com.uxplima.hubpvp.domain.MoneyGrant;

public interface CoinPurse {

    boolean pay(UUID player, List<MoneyGrant> money);
}
