package com.uxplima.hubpvp.adapter.outbound;

import java.util.Base64;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

import org.bukkit.Server;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import com.uxplima.hubpvp.application.port.PvpArena;
import com.uxplima.hubpvp.domain.SavedInventory;
import com.uxplima.uxmlib.scheduler.Scheduler;
import org.jspecify.annotations.Nullable;

public final class BukkitPvpArena implements PvpArena {

    private static final int MAIN_HAND_SLOT_LIMIT = 9;

    private final Server server;
    private final Scheduler scheduler;
    private final SpecItems items;
    private final ToggleItems toggleItems;
    private final PluginSettings settings;

    public BukkitPvpArena(
            Server server, Scheduler scheduler, SpecItems items, ToggleItems toggleItems, PluginSettings settings) {
        this.server = Objects.requireNonNull(server, "server");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.items = Objects.requireNonNull(items, "items");
        this.toggleItems = Objects.requireNonNull(toggleItems, "toggleItems");
        this.settings = Objects.requireNonNull(settings, "settings");
    }

    @Override
    public CompletableFuture<SavedInventory> takeInventory(UUID player) {
        Objects.requireNonNull(player, "player");
        CompletableFuture<SavedInventory> answer = new CompletableFuture<>();

        Player online = server.getPlayer(player);
        if (online == null) {
            answer.completeExceptionally(new IllegalStateException("the player left before their items were taken"));
            return answer;
        }
        onOwnerThread(online, () -> {
            Player current = server.getPlayer(player);
            if (current == null) {
                answer.completeExceptionally(
                        new IllegalStateException("the player left before their items were taken"));
                return;
            }
            try {
                PlayerInventory inventory = current.getInventory();
                SavedInventory saved =
                        new SavedInventory(encode(inventory.getContents()), heldSlot(inventory.getHeldItemSlot()));
                inventory.clear();
                answer.complete(saved);
            } catch (RuntimeException failed) {
                answer.completeExceptionally(failed);
            }
        });
        return answer;
    }

    @Override
    public void giveKit(UUID player) {
        Objects.requireNonNull(player, "player");
        PluginSettings.Kit kit = settings.current().kit();

        withPlayer(player, current -> {
            PlayerInventory inventory = current.getInventory();
            inventory.clear();
            piece(kit, KitSlot.HELMET, current, inventory::setHelmet);
            piece(kit, KitSlot.CHESTPLATE, current, inventory::setChestplate);
            piece(kit, KitSlot.LEGGINGS, current, inventory::setLeggings);
            piece(kit, KitSlot.BOOTS, current, inventory::setBoots);
            piece(kit, KitSlot.OFF_HAND, current, inventory::setItemInOffHand);
            piece(kit, KitSlot.WEAPON, current, weapon -> inventory.setItem(kit.weaponSlot(), weapon));

            for (Map.Entry<Integer, ItemSpec> extra : kit.extras().entrySet()) {
                items.build(extra.getValue(), current).ifPresent(item -> inventory.setItem(extra.getKey(), item));
            }
            inventory.setHeldItemSlot(kit.weaponSlot());
            if (settings.current().toggleItem().availableInPvp()) {
                toggleItems.placeInArena(current);
            }
        });
    }

    @Override
    public CompletableFuture<Void> returnInventory(UUID player, SavedInventory saved) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(saved, "saved");
        CompletableFuture<Void> handedBack = new CompletableFuture<>();

        Player online = server.getPlayer(player);
        if (online == null) {
            handedBack.completeExceptionally(new IllegalStateException("the player is not on the server"));
            return handedBack;
        }
        onOwnerThread(online, () -> {
            Player current = server.getPlayer(player);
            if (current == null) {
                handedBack.completeExceptionally(new IllegalStateException("the player is not on the server"));
                return;
            }
            try {
                PlayerInventory inventory = current.getInventory();
                inventory.clear();
                inventory.setContents(decode(saved.items()));
                inventory.setHeldItemSlot(saved.heldSlot());
                handedBack.complete(null);
            } catch (RuntimeException failed) {
                handedBack.completeExceptionally(failed);
            }
        });
        return handedBack;
    }

    private void piece(PluginSettings.Kit kit, KitSlot slot, Player holder, Consumer<ItemStack> place) {
        ItemSpec spec = kit.pieces().get(slot);
        if (spec != null) {
            items.build(spec, holder).ifPresent(place);
        }
    }

    private void withPlayer(UUID playerId, Consumer<Player> action) {
        Player player = server.getPlayer(playerId);
        if (player == null) {
            return;
        }
        onOwnerThread(player, () -> {
            Player current = server.getPlayer(playerId);
            if (current != null) {
                action.accept(current);
            }
        });
    }

    private void onOwnerThread(Player player, Runnable work) {
        if (server.isOwnedByCurrentRegion(player)) {
            work.run();
            return;
        }
        scheduler.entity(player, work);
    }

    static String encode(@Nullable ItemStack[] contents) {
        ItemStack[] filled = new ItemStack[contents.length];
        for (int slot = 0; slot < contents.length; slot++) {
            ItemStack held = contents[slot];
            filled[slot] = held == null ? ItemStack.empty() : held;
        }
        return Base64.getEncoder().encodeToString(ItemStack.serializeItemsAsBytes(filled));
    }

    static ItemStack[] decode(String encoded) {
        return ItemStack.deserializeItemsFromBytes(Base64.getDecoder().decode(encoded));
    }

    private static int heldSlot(int reported) {
        return Math.clamp(reported, 0, MAIN_HAND_SLOT_LIMIT - 1);
    }
}
