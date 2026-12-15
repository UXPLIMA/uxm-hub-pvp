package com.uxplima.hubpvp.adapter;

import java.util.Objects;
import java.util.Set;

public final class ValueNames {

    private static final Set<String> SUPPLIED = Set.of("rank");

    private ValueNames() {}

    public static boolean supplied(String name) {
        return SUPPLIED.contains(Objects.requireNonNull(name, "name"));
    }
}
