package dev.ellireese.wayfarer;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.Map;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.alchemy.PotionContents;
import org.slf4j.LoggerFactory;

public final class WayfarerConfig {
    public enum Potion {
        HOME("home", "compass"),
        RETURNING("returning", "ender_pearl"),
        WANDERLUST("wanderlust", "chorus_fruit"),
        FRIENDSHIP("friendship", "ender_eye");

        public final String id;
        public final String defaultReagent;

        Potion(String id, String defaultReagent) {
            this.id = id;
            this.defaultReagent = defaultReagent;
        }
    }

    public record Settings(boolean enabled, Identifier basePotion, Identifier reagent,
                           Set<Identifier> disabledDimensions, boolean clericTradeEnabled) {
        public boolean customRecipe(Potion potion) {
            return !basePotion.equals(vanilla("awkward")) || !reagent.equals(vanilla(potion.defaultReagent));
        }
    }

    private static final org.slf4j.Logger LOGGER = LoggerFactory.getLogger("wayfarer");
    private static Map<Potion, Settings> settings = Map.copyOf(defaults());

    private static double playerHeadDropChance = 0.5;
    private static boolean potionStackingEnabled;

    public static boolean potionStackingEnabled() {
        return potionStackingEnabled;
    }

    public static double playerHeadDropChance() {
        return playerHeadDropChance;
    }

    private WayfarerConfig() {}

    public static void load(Path directory) {
        Path file = directory.resolve("wayfarer-potions.json");
        var loaded = defaults();
        playerHeadDropChance = 0.5;
        potionStackingEnabled = false;
        try {
            if (Files.notExists(file)) {
                Files.createDirectories(directory);
                JsonObject json = new JsonObject();
                json.addProperty("playerHeadDropChance", playerHeadDropChance);
                json.addProperty("potionStackingEnabled", false);
                loaded.forEach((potion, values) -> {
                    JsonObject section = new JsonObject();
                    section.addProperty("enabled", values.enabled());
                    section.addProperty("basePotion", values.basePotion().toString());
                    section.addProperty("reagent", values.reagent().toString());
                    section.add("disabledDimensions", new JsonArray());
                    section.addProperty("clericTradeEnabled", values.clericTradeEnabled());
                    json.add(potion.id, section);
                });
                try (var writer = Files.newBufferedWriter(file, java.nio.file.StandardOpenOption.CREATE_NEW,
                        java.nio.file.StandardOpenOption.WRITE)) {
                    new GsonBuilder().setPrettyPrinting().create().toJson(json, writer);
                }
            } else {
                try (var reader = Files.newBufferedReader(file)) {
                    JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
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
                                readBoolean(fields, potion.id + ".clericTradeEnabled", "clericTradeEnabled", fallback.clericTradeEnabled())));
                    }
                }
            }
        } catch (IOException | com.google.gson.JsonParseException | IllegalStateException e) {
            LOGGER.warn("Could not load Wayfarer Potions config. Using defaults.", e);
            loaded = defaults();
            potionStackingEnabled = false;
        }
        settings = Map.copyOf(loaded);
    }

    private static EnumMap<Potion, Settings> defaults() {
        var defaults = new EnumMap<Potion, Settings>(Potion.class);
        for (Potion potion : Potion.values()) {
            defaults.put(potion, new Settings(true, vanilla("awkward"), vanilla(potion.defaultReagent), Set.of(), true));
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
            case "friendship" -> Potion.FRIENDSHIP;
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
