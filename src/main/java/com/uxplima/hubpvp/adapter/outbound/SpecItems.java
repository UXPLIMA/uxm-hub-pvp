package com.uxplima.hubpvp.adapter.outbound;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import net.kyori.adventure.text.Component;

import com.uxplima.uxmlib.item.ItemBuilder;
import com.uxplima.uxmlib.item.Items;
import com.uxplima.uxmlib.text.Text;
import com.uxplima.uxmlib.text.message.Messages;
import com.uxplima.uxmlib.text.style.Styler;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

public final class SpecItems {

    private final Styler styler;
    private final Supplier<Messages> messages;
    private final Logger logger;

    public SpecItems(Styler styler, Supplier<Messages> messages, Logger logger) {
        this.styler = Objects.requireNonNull(styler, "styler");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.logger = Objects.requireNonNull(logger, "logger");
    }

    public java.util.Optional<ItemStack> build(ItemSpec spec, Player holder) {
        Objects.requireNonNull(spec, "spec");
        Objects.requireNonNull(holder, "holder");

        Material material = Material.matchMaterial(spec.material());
        if (material == null) {
            logger.warn("Unknown material '{}'; the item was skipped", spec.material());
            return java.util.Optional.empty();
        }

        ItemBuilder builder = ItemBuilder.of(material).amount(spec.amount());
        if (!spec.name().isEmpty()) {
            builder.name(line(spec.name(), holder));
        }
        if (!spec.lore().isEmpty()) {
            builder.lore(lore(spec, holder));
        }
        applyEnchants(spec, builder);
        applyFlags(spec, builder);
        builder.unbreakable(spec.unbreakable()).glow(spec.glow());
        if (spec.hideVanillaTooltip()) {
            builder.vanillaTooltip(false);
        }
        spec.customModelData().ifPresent(builder::customModelData);
        return java.util.Optional.of(builder.build());
    }

    public ItemStack worded(ItemSpec spec, Locale locale, @Nullable String viewerName, ItemStack real) {
        Objects.requireNonNull(spec, "spec");
        Objects.requireNonNull(locale, "locale");
        Objects.requireNonNull(real, "real");
        ItemBuilder words = ItemBuilder.of(real.getType());
        if (!spec.name().isEmpty()) {
            words.name(line(spec.name(), locale, viewerName));
        }
        if (!spec.lore().isEmpty()) {
            List<Component> lines = new ArrayList<>(spec.lore().size());
            for (String line : spec.lore()) {
                lines.add(line(line, locale, viewerName));
            }
            words.lore(lines);
        }
        ItemMeta drawn = words.build().getItemMeta();
        ItemStack shown = real.clone();
        shown.editMeta(meta -> {
            meta.displayName(drawn.displayName());
            meta.lore(drawn.lore());
        });
        return shown;
    }

    private List<Component> lore(ItemSpec spec, Player holder) {
        List<Component> lines = new ArrayList<>(spec.lore().size());
        for (String line : spec.lore()) {
            lines.add(line(line, holder));
        }
        return lines;
    }

    private Component line(String operatorText, Player holder) {
        Messages words = messages.get();
        if (words.isCatalogLine(operatorText)) {
            return words.renderLine(holder, operatorText);
        }
        return Text.mini(styler.apply(operatorText, words.localeOf(holder)));
    }

    private Component line(String operatorText, Locale locale, @Nullable String viewerName) {
        Messages words = messages.get();
        if (words.isCatalogLine(operatorText)) {
            return words.renderLine(locale, viewerName, operatorText);
        }
        return Text.mini(styler.apply(operatorText, locale));
    }

    private void applyEnchants(ItemSpec spec, ItemBuilder builder) {
        for (Map.Entry<String, Integer> enchant : spec.enchants().entrySet()) {
            try {
                builder.enchant(Items.enchantment(enchant.getKey().toLowerCase(Locale.ROOT)), enchant.getValue());
            } catch (RuntimeException unknown) {
                logger.warn("Unknown enchantment '{}'; it was skipped", enchant.getKey(), unknown);
            }
        }
    }

    private void applyFlags(ItemSpec spec, ItemBuilder builder) {
        for (String raw : spec.flags()) {
            try {
                builder.flags(ItemFlag.valueOf(raw.strip().toUpperCase(Locale.ROOT)));
            } catch (IllegalArgumentException unknown) {
                logger.warn("Unknown item flag '{}'; it was skipped", raw, unknown);
            }
        }
    }
}
