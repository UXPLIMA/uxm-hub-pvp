package com.uxplima.hubpvp.adapter.outbound;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

import org.bukkit.Server;
import org.bukkit.entity.Player;

import com.uxplima.hubpvp.application.port.CoinPurse;
import com.uxplima.hubpvp.domain.MoneyGrant;
import com.uxplima.uxmlib.condition.Wallet;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

public final class WalletCoinPurse implements CoinPurse {

    private final Server server;
    private final Wallet wallet;
    private final Logger logger;

    public WalletCoinPurse(Server server, Wallet wallet, Logger logger) {
        this.server = Objects.requireNonNull(server, "server");
        this.wallet = Objects.requireNonNull(wallet, "wallet");
        this.logger = Objects.requireNonNull(logger, "logger");
    }

    @Override
    public boolean pay(UUID player, List<MoneyGrant> money) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(money, "money");
        if (money.isEmpty()) {
            return true;
        }
        @Nullable Player online = server.getPlayer(player);
        if (online == null) {
            return false;
        }
        boolean all = true;
        for (MoneyGrant grant : money) {
            all &= pay(online, grant);
        }
        return all;
    }

    private boolean pay(Player online, MoneyGrant grant) {
        try {
            return wallet.deposit(online, grant.backend(), grant.amount().doubleValue());
        } catch (RuntimeException economyFailed) {
            logger.warn("The {} economy threw while paying {}", grant.backend(), online.getName(), economyFailed);
            return false;
        }
    }
}
