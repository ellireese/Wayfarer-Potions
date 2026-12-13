package dev.ellireese.wayfarer;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.EnumMap;
import java.util.Map;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.alchemy.PotionContents;
import org.slf4j.LoggerFactory;

public final class WayfarerConfig {
    private static final double DEFAULT_HEAD_DROP_CHANCE = 0.5;

    public enum Potion {
        HOME("home", "compass", "splashToThrowerBed"),
        RETURNING("returning", "ender_pearl", null),
        WANDERLUST("wanderlust", "chorus_fruit", "splashSharedDestination"),
        FRIENDSHIP("friendship", "ender_eye", "splashEnabled");

        public final String id;
        public final String defaultReagent;
        private final String splashSetting;

        Potion(String id, String defaultReagent, String splashSetting) {
            this.id = id;
            this.defaultReagent = defaultReagent;
            this.splashSetting = splashSetting;
        }
    }

    public record Settings(boolean enabled, Identifier basePotion, Identifier reagent,
                           Set<Identifier> disabledDimensions, boolean clericTradeEnabled, boolean specialSplash) {
        public boolean customRecipe(Potion potion) {
            return !basePotion.equals(vanilla("awkward")) || !reagent.equals(vanilla(potion.defaultReagent));
        }
    }

    private static final org.slf4j.Logger LOGGER = LoggerFactory.getLogger("wayfarer");
    private static Map<Potion, Settings> settings = Map.copyOf(defaults());

    private static double playerHeadDropChance = DEFAULT_HEAD_DROP_CHANCE;
    private static boolean playerHeadDropsEnabled;
    private static boolean potionStackingEnabled;

    public static boolean potionStackingEnabled() {
        return potionStackingEnabled;
    }

    public static double playerHeadDropChance() {
        return playerHeadDropChance;
    }

    public static boolean playerHeadDropsEnabled() {
        return playerHeadDropsEnabled;
    }

    private WayfarerConfig() {}

    public static void load(Path directory) {
        Path file = directory.resolve("wayfarer-potions.json");
        var loaded = defaults();
        playerHeadDropChance = DEFAULT_HEAD_DROP_CHANCE;
        playerHeadDropsEnabled = false;
        potionStackingEnabled = false;
        try {
            if (Files.notExists(file)) {
                Files.createDirectories(directory);
                JsonObject json = new JsonObject();
                json.add("_notes", configNotes());
                json.addProperty("playerHeadDropsEnabled", false);
                json.addProperty("playerHeadDropChance", playerHeadDropChance);
                json.addProperty("potionStackingEnabled", false);
                loaded.forEach((potion, values) -> {
                    JsonObject section = new JsonObject();
                    section.addProperty("enabled", values.enabled());
                    section.addProperty("basePotion", values.basePotion().toString());
                    section.addProperty("reagent", values.reagent().toString());
                    section.add("disabledDimensions", new JsonArray());
                    section.addProperty("clericTradeEnabled", values.clericTradeEnabled());
                    if (potion.splashSetting != null) {
                        section.addProperty(potion.splashSetting, values.specialSplash());
                    }
                    json.add(potion.id, section);
                });
                try (var writer = Files.newBufferedWriter(file, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE)) {
                    new GsonBuilder().setPrettyPrinting().create().toJson(json, writer);
                }
            } else {
                JsonObject json;
                try (var reader = Files.newBufferedReader(file)) {
                    json = JsonParser.parseReader(reader).getAsJsonObject();
                }
                playerHeadDropsEnabled = readBoolean(json, "playerHeadDropsEnabled", "playerHeadDropsEnabled", false);
                potionStackingEnabled = readBoolean(json, "potionStackingEnabled", "potionStackingEnabled", false);
                var chance = json.get("playerHeadDropChance");
                if (chance != null) {
                    if (chance.isJsonPrimitive() && chance.getAsJsonPrimitive().isNumber()
                            && chance.getAsDouble() >= 0 && chance.getAsDouble() <= 1) {
                        playerHeadDropChance = chance.getAsDouble();
                    } else {
                        LOGGER.warn("Invalid playerHeadDropChance. Expected a number from 0 to 1. Using 0.5.");
                    }
                }
                for (Potion potion : Potion.values()) {
                    if (!json.has(potion.id)) {
                        continue;
                    }
                    var section = json.get(potion.id);
                    if (!section.isJsonObject()) {
                        LOGGER.warn("Invalid config section {}. Using defaults.", potion.id);
                        continue;
                    }
                    var fields = section.getAsJsonObject();
                    var fallback = loaded.get(potion);
                    loaded.put(potion, new Settings(
                            readBoolean(fields, potion.id + ".enabled", "enabled", fallback.enabled()),
                            readId(fields, potion, "basePotion", fallback.basePotion()),
                            readId(fields, potion, "reagent", fallback.reagent()),
                            readDimensions(fields, potion),
                            readBoolean(fields, potion.id + ".clericTradeEnabled", "clericTradeEnabled", fallback.clericTradeEnabled()),
                            potion.splashSetting != null && readBoolean(fields, potion.id + "." + potion.splashSetting, potion.splashSetting, false)));
                }
                updateConfigFile(file, json);
            }
        } catch (IOException | com.google.gson.JsonParseException | IllegalStateException e) {
            LOGGER.warn("Could not load Wayfarer Potions config. Using defaults.", e);
            loaded = defaults();
            playerHeadDropChance = DEFAULT_HEAD_DROP_CHANCE;
            playerHeadDropsEnabled = false;
            potionStackingEnabled = false;
        }
        settings = Map.copyOf(loaded);
    }

    private static JsonObject configNotes() {
        var notes = new JsonObject();
        notes.addProperty("editing", "Edit the server config for multiplayer or this instance's config for single-player. Restart after editing. These notes are ignored by the mod.");
        notes.addProperty("playerHeadDropsEnabled", "Default false. Set to true to allow named heads to drop when one player kills another. Keep Inventory still prevents the drop.");
        notes.addProperty("playerHeadDropChance", "Applies only when head drops are enabled. Use a number from 0 (never) to 1 (always). Default 0.5 means 50%.");
        notes.addProperty("potionStackingEnabled", "Default false. Set to true to allow stacks of up to 16. Match this setting on client and server for consistent inventory previews.");
        notes.addProperty("home", "Teleports each affected player to their own last recorded bed.");
        notes.addProperty("returning", "Teleports each affected player to their own last recorded death location.");
        notes.addProperty("wanderlust", "Chooses a separate random destination for each affected player in the current dimension. The built-in End restriction still applies.");
        notes.addProperty("friendship", "Brew an unlinked potion and craft it with a player head. The linked player must be online and accept the request. No cleric variant.");
        var groupSplash = new JsonObject();
        groupSplash.addProperty("home.splashToThrowerBed", "Default false. If true, affected players go to the thrower's recorded bed. Without a player thrower or a recorded bed, the splash cannot teleport anyone.");
        groupSplash.addProperty("wanderlust.splashSharedDestination", "Default false. If true, affected players share one destination chosen by Wayfarer. The built-in End restriction and cooldown apply, even with FTB Essentials installed.");
        groupSplash.addProperty("friendship.splashEnabled", "Default false. If true, brew Friendship with gunpowder. A linked splash sends one consent request for the affected players. Unlinked splashes can be bound with a head.");
        notes.add("groupSplash", groupSplash);
        var potionSettings = new JsonObject();
        potionSettings.addProperty("enabled", "Default true. Set to false to disable the potion's brewing, use, and any cleric trade or Friendship linking.");
        potionSettings.addProperty("basePotion", "Potion ID for the brewing base. Default minecraft:awkward.");
        potionSettings.addProperty("reagent", "Item ID for the brewing ingredient. Defaults are compass, ender pearl, chorus fruit, and eye of ender, respectively.");
        potionSettings.addProperty("disabledDimensions", "List of dimension IDs where the potion cannot be used or take effect. Default empty. Example: [minecraft:the_nether].");
        potionSettings.addProperty("clericTradeEnabled", "Default true. Set to false to disable that potion's Expert cleric trade, including existing offers. Friendship has no cleric trade.");
        notes.add("potionSettings", potionSettings);
        return notes;
    }

    private static void updateConfigFile(Path file, JsonObject json) {
        boolean needsSplashSettings = false;
        for (var potion : Potion.values()) {
            if (potion.splashSetting != null && (!json.has(potion.id)
                    || json.get(potion.id).isJsonObject() && !json.getAsJsonObject(potion.id).has(potion.splashSetting))) {
                needsSplashSettings = true;
            }
        }
        boolean needsNotes = !json.has("_notes") || !json.get("_notes").isJsonObject()
                || !json.getAsJsonObject("_notes").has("groupSplash");
        if (!needsNotes && !needsSplashSettings && json.has("playerHeadDropsEnabled") && json.has("playerHeadDropChance")) {
            return;
        }
        try {
            var updated = new JsonObject();
            updated.add("_notes", needsNotes ? configNotes() : json.get("_notes"));
            if (!json.has("playerHeadDropsEnabled")) {
                updated.addProperty("playerHeadDropsEnabled", false);
            }
            if (!json.has("playerHeadDropChance")) {
                updated.addProperty("playerHeadDropChance", DEFAULT_HEAD_DROP_CHANCE);
            }
            json.entrySet().stream().filter(entry -> !entry.getKey().equals("_notes"))
                    .forEach(entry -> updated.add(entry.getKey(), entry.getValue()));
            for (var potion : Potion.values()) {
                if (potion.splashSetting == null) {
                    continue;
                }
                if (!updated.has(potion.id)) {
                    updated.add(potion.id, new JsonObject());
                }
                if (updated.get(potion.id).isJsonObject() && !updated.getAsJsonObject(potion.id).has(potion.splashSetting)) {
                    updated.getAsJsonObject(potion.id).addProperty(potion.splashSetting, false);
                }
            }
            Path temporary = Files.createTempFile(file.getParent(), "wayfarer-potions-", ".tmp");
            try {
                try (var writer = Files.newBufferedWriter(temporary)) {
                    new GsonBuilder().setPrettyPrinting().create().toJson(updated, writer);
                }
                Files.move(temporary, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } finally {
                Files.deleteIfExists(temporary);
            }
        } catch (IOException e) {
            LOGGER.warn("Could not add new Wayfarer Potions settings and notes to {}.", file, e);
        }
    }

    private static EnumMap<Potion, Settings> defaults() {
        var defaults = new EnumMap<Potion, Settings>(Potion.class);
        for (Potion potion : Potion.values()) {
            defaults.put(potion, new Settings(true, vanilla("awkward"), vanilla(potion.defaultReagent), Set.of(), true, false));
        }
        return defaults;
    }

    public static Settings get(Potion potion) {
        return settings.get(potion);
    }

    public static boolean enabled(Potion potion) {
        return get(potion).enabled();
    }

    public static Potion identify(Identifier item, PotionContents contents) {
        Identifier id = contents == null ? item
                : contents.potion().flatMap(net.minecraft.core.Holder::unwrapKey).map(net.minecraft.resources.ResourceKey::identifier).orElse(item);
        if (!id.getNamespace().equals("wayfarer")) {
            return null;
        }
        return switch (id.getPath()) {
            case "home" -> Potion.HOME;
            case "returning" -> Potion.RETURNING;
            case "wanderlust" -> Potion.WANDERLUST;
            case "friendship", "splash_friendship" -> Potion.FRIENDSHIP;
            default -> null;
        };
    }

    public static Potion identify(net.minecraft.world.item.ItemStack stack) {
        return identify(BuiltInRegistries.ITEM.getKey(stack.getItem()),
                stack.get(net.minecraft.core.component.DataComponents.POTION_CONTENTS));
    }

    public static boolean isWayfarerPotion(net.minecraft.world.item.ItemStack stack) {
        var item = stack.getItem();
        return (item instanceof net.minecraft.world.item.PotionItem || item instanceof net.minecraft.world.item.ThrowablePotionItem)
                && identify(stack) != null;
    }

    public static boolean isDisabled(net.minecraft.world.item.ItemStack stack) {
        var potion = identify(stack);
        return potion != null && !enabled(potion);
    }

    public static boolean blockedIn(Potion potion, net.minecraft.world.level.Level level) {
        return potion != null && get(potion).disabledDimensions().contains(level.dimension().identifier());
    }

    public static boolean blockClericTrade(net.minecraft.world.entity.Entity merchant, net.minecraft.world.item.ItemStack stack) {
        if (!(merchant instanceof net.minecraft.world.entity.npc.villager.Villager villager)
                || !villager.getVillagerData().profession().is(net.minecraft.world.entity.npc.villager.VillagerProfession.CLERIC)) {
            return false;
        }
        var potion = identify(stack);
        return potion != null && !get(potion).clericTradeEnabled();
    }

    private static boolean readBoolean(JsonObject fields, String setting, String key, boolean fallback) {
        var value = fields.get(key);
        if (value == null) {
            return fallback;
        }
        if (value.isJsonPrimitive() && value.getAsJsonPrimitive().isBoolean()) {
            return value.getAsBoolean();
        }
        LOGGER.warn("Invalid {}. Using {}.", setting, fallback);
        return fallback;
    }

    private static Set<Identifier> readDimensions(JsonObject fields, Potion potion) {
        var field = fields.get("disabledDimensions");
        if (field == null) {
            return Set.of();
        }
        if (!field.isJsonArray()) {
            LOGGER.warn("Invalid {}.disabledDimensions. Expected an array of dimension IDs.", potion.id);
            return Set.of();
        }
        var dimensions = new HashSet<Identifier>();
        for (var value : field.getAsJsonArray()) {
            if (value.isJsonPrimitive() && value.getAsJsonPrimitive().isString() && !value.getAsString().isBlank()) {
                var id = Identifier.tryParse(value.getAsString());
                if (id != null) {
                    dimensions.add(id);
                    continue;
                }
            }
            LOGGER.warn("Ignoring invalid dimension ID in {}.disabledDimensions: {}", potion.id, value);
        }
        return Set.copyOf(dimensions);
    }

    private static Identifier readId(JsonObject fields, Potion potion, String key, Identifier fallback) {
        var value = fields.get(key);
        if (value == null) {
            return fallback;
        }
        if (value.isJsonPrimitive() && value.getAsJsonPrimitive().isString()) {
            var id = Identifier.tryParse(value.getAsString());
            if (id != null && !value.getAsString().isBlank()) {
                return id;
            }
        }
        LOGGER.warn("Invalid {}.{}. Using {}.", potion.id, key, fallback);
        return fallback;
    }

    private static Identifier vanilla(String path) {
        return Identifier.fromNamespaceAndPath("minecraft", path);
    }
}
