package com.uxplima.hubpvp.adapter.outbound;

import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

import com.uxplima.uxmlib.item.HeldItems;
import com.uxplima.uxmlib.item.Items;
import com.uxplima.uxmlib.item.Pdc;
import org.jspecify.annotations.Nullable;

public final class ToggleItems {

    private static final NamespacedKey MARK =
            Objects.requireNonNull(NamespacedKey.fromString("uxmhubpvp:toggle"), "toggle key");

    private static final byte LOBBY_FACE = 1;

    private static final byte ARENA_FACE = 2;

    private final SpecItems items;
    private final PluginSettings settings;

    public ToggleItems(SpecItems items, PluginSettings settings) {
        this.items = Objects.requireNonNull(items, "items");
        this.settings = Objects.requireNonNull(settings, "settings");
    }

    public Optional<ItemStack> build(Player holder) {
        PluginSettings.ToggleItem toggle = settings.current().toggleItem();
        return build(toggle, toggle.item(), holder, LOBBY_FACE);
    }

    public Optional<ItemStack> buildForArena(Player holder) {
        PluginSettings.ToggleItem toggle = settings.current().toggleItem();
        return build(toggle, toggle.faceInArena(), holder, ARENA_FACE);
    }

    private Optional<ItemStack> build(
            PluginSettings.ToggleItem toggle, Optional<ItemSpec> face, Player holder, byte which) {
        if (!toggle.enabled() || face.isEmpty()) {
            return Optional.empty();
        }
        return items.build(face.orElseThrow(), holder).map(item -> {
            Items.editPdc(item, container -> container.set(MARK, PersistentDataType.BYTE, which));
            return item;
        });
    }

    public Optional<ItemStack> worded(ItemStack real, Locale locale, @Nullable String viewerName) {
        PluginSettings.ToggleItem toggle = settings.current().toggleItem();
        boolean arena = Pdc.read(real)
                .get(MARK, PersistentDataType.BYTE)
                .filter(which -> which == ARENA_FACE)
                .isPresent();
        Optional<ItemSpec> face = arena ? toggle.faceInArena() : toggle.item();
        return face.map(spec -> items.worded(spec, locale, viewerName, real));
    }

    public boolean isToggle(@Nullable ItemStack item) {
        return item != null && !item.isEmpty() && Pdc.read(item).has(MARK, PersistentDataType.BYTE);
    }

    public void placeIn(Player player) {
        Objects.requireNonNull(player, "player");
        build(player)
                .ifPresent(item -> HeldItems.place(
                        player.getInventory(), settings.current().toggleItem().slot(), item, this::isToggle));
    }

    public void placeInArena(Player player) {
        Objects.requireNonNull(player, "player");
        buildForArena(player)
                .ifPresent(item -> player.getInventory()
                        .setItem(settings.current().toggleItem().arenaSlot(), item));
    }
}
