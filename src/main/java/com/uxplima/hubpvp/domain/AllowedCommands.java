package com.uxplima.hubpvp.domain;

import java.util.Locale;
import java.util.Objects;
import java.util.Set;

public record AllowedCommands(Set<String> labels) {

    public AllowedCommands {
        Objects.requireNonNull(labels, "labels");
        labels = Set.copyOf(labels.stream().map(AllowedCommands::normalise).toList());
    }

    public static AllowedCommands none() {
        return new AllowedCommands(Set.of());
    }

    public boolean permits(String raw) {
        Objects.requireNonNull(raw, "raw");
        return labels.contains(labelOf(raw));
    }

    public static String labelOf(String raw) {
        Objects.requireNonNull(raw, "raw");
        String trimmed = raw.strip();
        if (trimmed.startsWith("/")) {
            trimmed = trimmed.substring(1);
        }
        int firstSpace = trimmed.indexOf(' ');
        if (firstSpace >= 0) {
            trimmed = trimmed.substring(0, firstSpace);
        }
        return normalise(trimmed);
    }

    private static String normalise(String label) {
        String lowered = label.strip().toLowerCase(Locale.ROOT);
        int colon = lowered.indexOf(':');
        return colon >= 0 ? lowered.substring(colon + 1) : lowered;
    }
}
