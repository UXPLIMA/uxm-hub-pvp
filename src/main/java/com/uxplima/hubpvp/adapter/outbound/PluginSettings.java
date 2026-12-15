package com.uxplima.hubpvp.adapter.outbound;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;
import java.util.function.Supplier;

import com.uxplima.hubpvp.application.port.Moment;
import com.uxplima.hubpvp.domain.AllowedCommands;
import com.uxplima.hubpvp.domain.ArenaRules;
import com.uxplima.hubpvp.domain.GameGuards;
import com.uxplima.uxmlib.board.BoardSettings;
import com.uxplima.uxmlib.config.HoconConfig;
import com.uxplima.uxmlib.storage.sql.StorageSettings;
import com.uxplima.uxmlib.storage.sync.DataSynchronizers;
import com.uxplima.uxmlib.text.language.LanguageSettings;
import org.jspecify.annotations.Nullable;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;

public final class PluginSettings implements Supplier<ArenaRules> {

    public static boolean bringUpToDate(Path file, ClassLoader resources) {
        Objects.requireNonNull(file, "file");
        Objects.requireNonNull(resources, "resources");
        if (!Files.isRegularFile(file)) {
            return false;
        }
        HoconConfig config = HoconConfig.load(file);
        boolean moved = renameOldBlocks(config);
        boolean added = config.mergeDefaults("config.conf", resources);
        if (moved && !added) {
            config.save();
        }
        return moved || added;
    }

    public static final String KIT_FILE = "kit.conf";

    public static boolean moveKit(Path configFile) {
        Objects.requireNonNull(configFile, "configFile");
        Path kit = configFile.resolveSibling(KIT_FILE);
        if (!Files.isRegularFile(configFile) || Files.exists(kit)) {
            return false;
        }
        try {
            List<String> lines = new ArrayList<>(Files.readAllLines(configFile, StandardCharsets.UTF_8));
            int start = -1;
            for (int index = 0; index < lines.size(); index++) {
                if (lines.get(index).matches("kit\\s*=?\\s*\\{\\s*")) {
                    start = index;
                    break;
                }
            }
            if (start < 0) {
                return false;
            }
            int end = start + 1;
            while (end < lines.size() && !lines.get(end).equals("}")) {
                end++;
            }
            if (end == lines.size()) {
                return false;
            }
            int head = start;
            while (head > 0 && lines.get(head - 1).startsWith("#")) {
                head--;
            }
            List<String> moved = new ArrayList<>(lines.subList(head, end + 1));
            lines.subList(head, end + 1).clear();
            Files.write(kit, moved, StandardCharsets.UTF_8);
            Files.write(configFile, lines, StandardCharsets.UTF_8);
            return true;
        } catch (IOException failed) {
            throw new UncheckedIOException("cannot move the kit of " + configFile, failed);
        }
    }

    private static final List<String> VISUAL_KEYS =
            List.of("glow", "hit-particles", "hit-particle", "hit-particle-count", "kill-sound");

    static boolean renameOldBlocks(HoconConfig config) {
        ConfigurationNode effects = config.nodeAt("effects");
        boolean looks = VISUAL_KEYS.stream().anyMatch(key -> !effects.node(key).virtual());
        boolean moved = looks && renamed(config, "effects", "visuals");
        return renamed(config, "moments", "effects") || moved;
    }

    static boolean renamed(HoconConfig config, String from, String to) {
        ConfigurationNode old = config.nodeAt((Object[]) from.split("\\."));
        ConfigurationNode now = config.nodeAt((Object[]) to.split("\\."));
        if (old.virtual() || !now.virtual()) {
            return false;
        }
        now.from(old);
        Objects.requireNonNull(old.parent(), "parent").removeChild(old.key());
        return true;
    }

    public record ToggleItem(
            boolean enabled,
            boolean giveOnJoin,
            int slot,
            boolean availableInPvp,
            Optional<ItemSpec> item,
            int arenaSlot,
            Optional<ItemSpec> arenaItem) {

        public ToggleItem {
            Objects.requireNonNull(item, "item");
            Objects.requireNonNull(arenaItem, "arenaItem");
            if (slot < 0 || slot > 8) {
                throw new IllegalArgumentException("toggle-item.slot must be a hot bar slot, 0 to 8, got: " + slot);
            }
            if (arenaSlot < 0 || arenaSlot > 8) {
                throw new IllegalArgumentException(
                        "toggle-item.in-pvp.slot must be a hot bar slot, 0 to 8, got: " + arenaSlot);
            }
        }

        public Optional<ItemSpec> faceInArena() {
            return arenaItem.isPresent() ? arenaItem : item;
        }
    }

    public record Kit(Map<KitSlot, ItemSpec> pieces, int weaponSlot, Map<Integer, ItemSpec> extras) {

        public Kit {
            Objects.requireNonNull(pieces, "pieces");
            Objects.requireNonNull(extras, "extras");
            pieces = Map.copyOf(pieces);
            extras = Map.copyOf(extras);
            if (weaponSlot < 0 || weaponSlot > 8) {
                throw new IllegalArgumentException(
                        "kit.weapon-slot must be a hot bar slot, 0 to 8, got: " + weaponSlot);
            }
            for (Integer slot : extras.keySet()) {
                if (slot < 0 || slot > 35) {
                    throw new IllegalArgumentException("a kit extra must sit in slot 0 to 35, got: " + slot);
                }
            }
        }
    }

    public record SpawnPoint(String world, double x, double y, double z, float yaw, float pitch) {

        public SpawnPoint {
            Objects.requireNonNull(world, "world");
            if (world.isBlank()) {
                throw new IllegalArgumentException("a spawn point needs a world");
            }
        }
    }

    public record Respawn(boolean instant, Optional<SpawnPoint> spawn) {

        public Respawn {
            Objects.requireNonNull(spawn, "spawn");
        }
    }

    public record Effects(boolean glow, boolean hitParticles, String hitParticle, int hitParticleCount) {

        public Effects {
            Objects.requireNonNull(hitParticle, "hitParticle");
            if (hitParticleCount < 1) {
                throw new IllegalArgumentException(
                        "visuals.hit-particle-count must be at least 1, got: " + hitParticleCount);
            }
        }
    }

    public record Moments(Map<Moment, List<String>> lists) {

        public Moments {
            Objects.requireNonNull(lists, "lists");
            Map<Moment, List<String>> copied = new EnumMap<>(Moment.class);
            lists.forEach((moment, written) -> copied.put(moment, List.copyOf(written)));
            for (Moment moment : Moment.values()) {
                if (!copied.containsKey(moment)) {
                    throw new IllegalArgumentException("no list was read for the moment " + moment.id());
                }
            }
            lists = Collections.unmodifiableMap(copied);
        }

        public List<String> of(Moment moment) {
            Objects.requireNonNull(moment, "moment");
            return Objects.requireNonNull(lists.get(moment), moment.id());
        }
    }

    public record Economy(Duration treasuryWait) {

        public Economy {
            Objects.requireNonNull(treasuryWait, "treasuryWait");
            if (treasuryWait.isZero() || treasuryWait.isNegative()) {
                throw new IllegalArgumentException("economy.treasury-wait-ms must be positive, got: " + treasuryWait);
            }
        }
    }

    public record Snapshot(
            LanguageSettings language,
            StorageSettings storage,
            Duration syncEvery,
            Economy economy,
            ArenaRules rules,
            boolean onlyFightersMayFight,
            boolean showWarmUpBar,
            ToggleItem toggleItem,
            Kit kit,
            Respawn respawn,
            Effects effects,
            Moments moments,
            BoardSettings leaderboard) {

        public Snapshot {
            Objects.requireNonNull(language, "language");
            Objects.requireNonNull(storage, "storage");
            Objects.requireNonNull(syncEvery, "syncEvery");
            Objects.requireNonNull(economy, "economy");
            Objects.requireNonNull(rules, "rules");
            Objects.requireNonNull(moments, "moments");
            Objects.requireNonNull(toggleItem, "toggleItem");
            Objects.requireNonNull(kit, "kit");
            Objects.requireNonNull(respawn, "respawn");
            Objects.requireNonNull(effects, "effects");
            Objects.requireNonNull(leaderboard, "leaderboard");
        }
    }

    private final Path file;

    private volatile Snapshot current;

    public PluginSettings(Path file) {
        this.file = Objects.requireNonNull(file, "file");
        this.current = read();
    }

    public Snapshot current() {
        return current;
    }

    @Override
    public ArenaRules get() {
        return current.rules();
    }

    private final List<Runnable> afterReload = new ArrayList<>();

    public void afterReload(Runnable action) {
        afterReload.add(Objects.requireNonNull(action, "action"));
    }

    public void reload() {
        this.current = read();
        for (Runnable action : afterReload) {
            action.run();
        }
    }

    private Snapshot read() {
        HoconConfig config = HoconConfig.load(file);
        Path kitFile = file.resolveSibling(KIT_FILE);
        HoconConfig kit = Files.isRegularFile(kitFile) ? HoconConfig.load(kitFile) : config;
        return new Snapshot(
                language(config),
                readStorage(config),
                DataSynchronizers.every(config, "storage"),
                readEconomy(config),
                readRules(config),
                config.getBoolean("arena.only-fighters-may-fight", true),
                config.getBoolean("warm-up.show-action-bar", true),
                readToggleItem(config),
                readKit(kit),
                readRespawn(config),
                readEffects(config),
                readMoments(config),
                BoardSettings.read(config, "leaderboard"));
    }

    private Economy readEconomy(HoconConfig config) {
        return new Economy(Duration.ofMillis(config.getLong("economy.treasury-wait-ms", 250L)));
    }

    private static StorageSettings readStorage(HoconConfig config) {
        return StorageSettings.read(config, "storage", "hubpvp.db", "uxmhubpvp_");
    }

    private ArenaRules readRules(HoconConfig config) {
        return new ArenaRules(
                Duration.ofMillis(config.getLong("warm-up.enter-ms", 3_000L)),
                Duration.ofMillis(config.getLong("warm-up.leave-ms", 8_000L)),
                config.getDouble("warm-up.move-limit", 1.5d),
                Duration.ofMillis(config.getLong("combat-tag.duration-ms", 10_000L)),
                RewardMoney.read(config.getList("rewards.money", String.class), "rewards.money"),
                new AllowedCommands(Set.copyOf(config.getList("combat-tag.allowed-commands", String.class))),
                new GameGuards(config.getList("arena.hands-off-when", String.class)));
    }

    private ToggleItem readToggleItem(HoconConfig config) {
        int slot = config.getInt("toggle-item.slot", 8);
        return new ToggleItem(
                config.getBoolean("toggle-item.enabled", true),
                config.getBoolean("toggle-item.give-on-join", true),
                slot,
                config.getBoolean("toggle-item.available-in-pvp", true),
                itemAt(config, "toggle-item", "item"),
                config.getInt("toggle-item.in-pvp.slot", slot),
                itemAt(config, "toggle-item", "in-pvp", "item"));
    }

    private Kit readKit(HoconConfig config) {
        Map<KitSlot, ItemSpec> pieces = new EnumMap<>(KitSlot.class);
        for (KitSlot slot : KitSlot.values()) {
            itemAt(config, "kit", slot.name().toLowerCase(Locale.ROOT).replace('_', '-'))
                    .ifPresent(item -> pieces.put(slot, item));
        }

        Map<Integer, ItemSpec> extras = new LinkedHashMap<>();
        for (Map.Entry<Object, ? extends ConfigurationNode> entry :
                config.nodeAt("kit", "extras").childrenMap().entrySet()) {
            String rawSlot = String.valueOf(entry.getKey());
            readItem(entry.getValue()).ifPresent(item -> extras.put(slotNumber(rawSlot), item));
        }
        return new Kit(pieces, config.getInt("kit.weapon-slot", 0), extras);
    }

    private Respawn readRespawn(HoconConfig config) {
        ConfigurationNode spawn = config.nodeAt("respawn", "spawn");
        String world = spawn.node("world").getString("");
        Optional<SpawnPoint> point = world.isBlank()
                ? Optional.empty()
                : Optional.of(new SpawnPoint(
                        world,
                        spawn.node("x").getDouble(0.5d),
                        spawn.node("y").getDouble(64.0d),
                        spawn.node("z").getDouble(0.5d),
                        (float) spawn.node("yaw").getDouble(0.0d),
                        (float) spawn.node("pitch").getDouble(0.0d)));
        return new Respawn(config.getBoolean("respawn.instant", true), point);
    }

    private Effects readEffects(HoconConfig config) {
        return new Effects(
                config.getBoolean("visuals.glow", true),
                config.getBoolean("visuals.hit-particles", true),
                config.getString("visuals.hit-particle", "CRIT"),
                config.getInt("visuals.hit-particle-count", 12));
    }

    private static final Map<Moment, List<String>> SHIPPED_MOMENTS = shippedMoments();

    private static Map<Moment, List<String>> shippedMoments() {
        Map<Moment, List<String>> shipped = new EnumMap<>(Moment.class);
        shipped.put(Moment.PVP_ON, List.of("[message] @pvp.on"));
        shipped.put(Moment.PVP_OFF, List.of("[message] @pvp.off"));
        shipped.put(Moment.WARM_UP_ENTERING, List.of("[message] @pvp.warm-up-enter"));
        shipped.put(Moment.WARM_UP_LEAVING, List.of("[message] @pvp.warm-up-leave"));
        shipped.put(Moment.WARM_UP_CANCELLED, List.of("[message] @pvp.warm-up-cancelled"));
        shipped.put(Moment.WARM_UP_MOVED, List.of("[message] @pvp.warm-up-moved"));
        shipped.put(Moment.COMBAT_TAGGED, List.of("[message] @combat.tagged"));
        shipped.put(Moment.KILL, List.of("[message] @reward.kill", "[sound] entity.player.levelup 1.0 1.0"));
        shipped.put(Moment.KILL_PAID, List.of("[message] @reward.kill-coins"));
        shipped.put(Moment.DEATH, List.of("[message] @reward.death"));
        return Collections.unmodifiableMap(shipped);
    }

    private static Moments readMoments(HoconConfig config) {
        Map<Moment, List<String>> read = new EnumMap<>(Moment.class);
        for (Moment moment : Moment.values()) {
            String path = "effects." + moment.id();
            read.put(
                    moment,
                    config.nodeAt("effects", moment.id()).virtual()
                            ? SHIPPED_MOMENTS.get(moment)
                            : List.copyOf(config.getList(path, String.class)));
        }
        foldOldKillSound(config, read);
        return new Moments(read);
    }

    private static void foldOldKillSound(HoconConfig config, Map<Moment, List<String>> read) {
        if (config.nodeAt("visuals", "kill-sound").virtual()) {
            return;
        }
        String sound = config.getString("visuals.kill-sound", "").trim();
        if (sound.isBlank()) {
            return;
        }
        List<String> kill = new ArrayList<>(read.get(Moment.KILL));
        kill.removeIf(line -> line.startsWith("[sound] entity.player.levelup"));
        kill.add("[sound] %s %s %s"
                .formatted(
                        sound,
                        config.getDouble("visuals.kill-sound-volume", 1.0d),
                        config.getDouble("visuals.kill-sound-pitch", 1.0d)));
        read.put(Moment.KILL, List.copyOf(kill));
    }

    private Optional<ItemSpec> itemAt(HoconConfig config, String... path) {
        return readItem(config.nodeAt((Object[]) path));
    }

    private static Optional<ItemSpec> readItem(ConfigurationNode node) {
        String material = node.node("material").getString("");
        if (material.isBlank()) {
            return Optional.empty();
        }
        ConfigurationNode modelData = node.node("custom-model-data");
        Map<String, Integer> enchants = new LinkedHashMap<>();
        for (Map.Entry<Object, ? extends ConfigurationNode> entry :
                node.node("enchants").childrenMap().entrySet()) {
            enchants.put(String.valueOf(entry.getKey()), entry.getValue().getInt(1));
        }
        return Optional.of(new ItemSpec(
                material,
                node.node("amount").getInt(1),
                node.node("name").getString(""),
                strings(node.node("lore")),
                enchants,
                strings(node.node("flags")),
                node.node("unbreakable").getBoolean(false),
                node.node("glow").getBoolean(false),
                node.node("hide-vanilla-tooltip").getBoolean(false),
                modelData.virtual() ? OptionalInt.empty() : OptionalInt.of(modelData.getInt())));
    }

    private static List<String> strings(ConfigurationNode node) {
        try {
            List<String> value = node.getList(String.class);
            return value == null ? List.of() : new ArrayList<>(value);
        } catch (SerializationException malformed) {
            throw new IllegalArgumentException("'" + node.path() + "' must be a list of strings", malformed);
        }
    }

    private static int slotNumber(String raw) {
        try {
            return Integer.parseInt(raw.strip());
        } catch (NumberFormatException notANumber) {
            throw new IllegalArgumentException("a kit extra is keyed by its slot number, got: " + raw, notANumber);
        }
    }

    private static LanguageSettings language(HoconConfig config) {
        return new LanguageSettings(
                localeOf(config.getString("language.default", "en"), Locale.ENGLISH),
                config.getBoolean("language.follow-client", true),
                forcedLocale(config.getString("language.force", "")));
    }

    private static @Nullable Locale forcedLocale(String tag) {
        return tag.isBlank() ? null : localeOf(tag, Locale.ENGLISH);
    }

    private static Locale localeOf(String tag, Locale fallback) {
        Locale locale = Locale.forLanguageTag(tag.trim().replace('_', '-'));
        return locale.getLanguage().isEmpty() ? fallback : locale;
    }
}
