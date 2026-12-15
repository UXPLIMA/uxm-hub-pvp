package com.uxplima.hubpvp.domain;

public enum LeaveReason {
    TOGGLED,

    QUIT,

    SHUTDOWN,

    DEATH;

    public boolean abandonsTheFight() {
        return this == QUIT;
    }
}
