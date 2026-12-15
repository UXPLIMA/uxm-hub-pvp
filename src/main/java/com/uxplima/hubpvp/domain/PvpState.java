package com.uxplima.hubpvp.domain;

import java.util.Objects;

public sealed interface PvpState {

    boolean isFighting();

    record Off() implements PvpState {

        private static final Off INSTANCE = new Off();

        public static Off instance() {
            return INSTANCE;
        }

        @Override
        public boolean isFighting() {
            return false;
        }
    }

    record WarmingUp(WarmUpDirection direction, Anchor anchor) implements PvpState {

        public WarmingUp {
            Objects.requireNonNull(direction, "direction");
            Objects.requireNonNull(anchor, "anchor");
        }

        @Override
        public boolean isFighting() {
            return direction == WarmUpDirection.DISABLING;
        }
    }

    record On() implements PvpState {

        private static final On INSTANCE = new On();

        public static On instance() {
            return INSTANCE;
        }

        @Override
        public boolean isFighting() {
            return true;
        }
    }
}
