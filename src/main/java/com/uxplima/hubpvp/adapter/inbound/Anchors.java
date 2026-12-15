package com.uxplima.hubpvp.adapter.inbound;

import java.util.Objects;

import org.bukkit.Location;

import com.uxplima.hubpvp.domain.Anchor;

public final class Anchors {

    private Anchors() {}

    public static Anchor of(Location where) {
        Objects.requireNonNull(where, "where");
        return new Anchor(
                Objects.requireNonNull(where.getWorld(), "world").getName(), where.getX(), where.getY(), where.getZ());
    }
}
