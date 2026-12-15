package com.uxplima.hubpvp.adapter.outbound;

import java.util.Locale;

public final class Ratios {

    private Ratios() {}

    public static String format(double ratio) {
        return String.format(Locale.ROOT, "%.2f", ratio);
    }
}
