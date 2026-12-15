package com.uxplima.hubpvp.application.port;

import java.util.Objects;

public enum Moment {
    PVP_ON("pvp-on"),

    PVP_OFF("pvp-off"),

    WARM_UP_ENTERING("warm-up-entering"),

    WARM_UP_LEAVING("warm-up-leaving"),

    WARM_UP_CANCELLED("warm-up-cancelled"),

    WARM_UP_MOVED("warm-up-moved"),

    COMBAT_TAGGED("combat-tagged"),

    KILL("kill"),

    KILL_PAID("kill-paid"),

    DEATH("death");

    private final String id;

    Moment(String id) {
        this.id = id;
    }

    public String id() {
        Objects.requireNonNull(id, "id");
        return id;
    }
}
