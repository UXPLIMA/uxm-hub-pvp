package com.uxplima.hubpvp.adapter.outbound;

import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;

import org.bukkit.inventory.ItemStack;

import com.uxplima.uxmlib.packet.item.ItemView;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public final class ToggleItemView implements ItemView {

    private final ToggleItems toggles;
    private final Function<UUID, Optional<Locale>> languageOf;
    private final Function<UUID, @Nullable String> nameOf;

    public ToggleItemView(
            ToggleItems toggles, Function<UUID, Optional<Locale>> languageOf, Function<UUID, @Nullable String> nameOf) {
        this.toggles = Objects.requireNonNull(toggles, "toggles");
        this.languageOf = Objects.requireNonNull(languageOf, "languageOf");
        this.nameOf = Objects.requireNonNull(nameOf, "nameOf");
    }

    @Override
    public ItemStack shownTo(UUID viewer, ItemStack real) {
        if (!toggles.isToggle(real)) {
            return real;
        }
        Optional<Locale> language = languageOf.apply(viewer);
        if (language.isEmpty()) {
            return real;
        }
        return toggles.worded(real, language.get(), nameOf.apply(viewer)).orElse(real);
    }
}
