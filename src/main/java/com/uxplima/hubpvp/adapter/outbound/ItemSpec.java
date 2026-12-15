package com.uxplima.hubpvp.adapter.outbound;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.OptionalInt;

public record ItemSpec(
        String material,
        int amount,
        String name,
        List<String> lore,
        Map<String, Integer> enchants,
        List<String> flags,
        boolean unbreakable,
        boolean glow,
        boolean hideVanillaTooltip,
        OptionalInt customModelData) {

    public ItemSpec {
        Objects.requireNonNull(material, "material");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(lore, "lore");
        Objects.requireNonNull(enchants, "enchants");
        Objects.requireNonNull(flags, "flags");
        Objects.requireNonNull(customModelData, "customModelData");
        if (material.isBlank()) {
            throw new IllegalArgumentException("an item needs a material");
        }
        if (amount < 1 || amount > 99) {
            throw new IllegalArgumentException("an amount must be between 1 and 99, got: " + amount);
        }
        lore = List.copyOf(lore);
        enchants = Map.copyOf(enchants);
        flags = List.copyOf(flags);
        for (Map.Entry<String, Integer> enchant : enchants.entrySet()) {
            if (enchant.getValue() < 1) {
                throw new IllegalArgumentException(
                        "the enchantment " + enchant.getKey() + " needs a level of at least 1");
            }
        }
    }
}
