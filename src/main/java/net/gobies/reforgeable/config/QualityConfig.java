package net.gobies.reforgeable.config;

import com.google.gson.*;
import net.gobies.reforgeable.Reforgeable;
import net.gobies.reforgeable.compat.artifice.ArtificeCompat;
import net.gobies.reforgeable.compat.curios.CuriosCompat;
import net.gobies.reforgeable.compat.overgeared.OvergearedCompat;
import net.gobies.reforgeable.compat.spellbooks.SpellbooksCompat;
import net.gobies.reforgeable.util.Quality;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.neoforged.fml.loading.FMLPaths;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;

public class QualityConfig {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final File JSON_FILE = new File(FMLPaths.CONFIGDIR.get().toFile(), "reforgeable/qualities.json");
    private static final int CONFIG_VERSION = 1;

    public static List<String> WEAPON_QUALITIES = new ArrayList<>();
    public static List<String> TOOL_QUALITIES = new ArrayList<>();
    public static List<String> BOW_QUALITIES = new ArrayList<>();
    public static List<String> SHIELD_QUALITIES = new ArrayList<>();
    public static List<String> ROD_QUALITIES = new ArrayList<>();
    public static List<String> HELMET_QUALITIES = new ArrayList<>();
    public static List<String> CHESTPLATE_QUALITIES = new ArrayList<>();
    public static List<String> LEGGINGS_QUALITIES = new ArrayList<>();
    public static List<String> BOOTS_QUALITIES = new ArrayList<>();
    public static List<String> PET_QUALITIES = new ArrayList<>();
    public static List<String> CURIO_QUALITIES = new ArrayList<>();
    public static List<String> MAGIC_QUALITIES = new ArrayList<>();
    public static List<String> GUN_QUALITIES = new ArrayList<>();
    public static final Map<Attribute, AttributeModifier.Operation> ATTRIBUTE_OPERATION = new HashMap<>();

    public static final Map<String, List<Quality>> QUALITY_HOLDER = new HashMap<>();

    public static void loadJsonConfig() {
        if (!JSON_FILE.getParentFile().exists()) {
            boolean directoryCreated = JSON_FILE.getParentFile().mkdirs();
            if (!directoryCreated && !JSON_FILE.getParentFile().exists()) {
                Reforgeable.LOGGER.error("Failed to create configuration file");
                return;
            }
        }

        createDefaultJson();

        try (FileReader reader = new FileReader(JSON_FILE)) {
            JsonObject json = GSON.fromJson(reader, JsonObject.class);
            if (json != null) {
                QUALITY_HOLDER.clear();
                ATTRIBUTE_OPERATION.clear();
                List<String> operations = getList(json, "attribute_operations");
                for (String operationLine : operations) {
                    if (operationLine == null || !operationLine.contains(";")) continue;
                    String[] tokens = operationLine.split(";");
                    if (tokens.length < 2) continue;
                    String registryPath = tokens[0].trim();
                    Attribute attribute = BuiltInRegistries.ATTRIBUTE.get(ResourceLocation.parse(registryPath));
                    if (attribute != null) {
                        try {
                            AttributeModifier.Operation operation = AttributeModifier.Operation.valueOf(tokens[1].toUpperCase());
                            ATTRIBUTE_OPERATION.put(attribute, operation);
                        } catch (IllegalArgumentException e) {
                            Reforgeable.LOGGER.error("Invalid attribute operation configured: {}", tokens[1]);
                        }
                    }
                }
                registerCategory(json, "weapon");
                registerCategory(json, "tool");
                registerCategory(json, "bow");
                registerCategory(json, "shield");
                registerCategory(json, "rod");
                registerCategory(json, "helmet");
                registerCategory(json, "chestplate");
                registerCategory(json, "leggings");
                registerCategory(json, "boots");
                registerCategory(json, "pet");
                if (CuriosCompat.isLoaded()) {
                    registerCategory(json, "curio");
                }
                if (SpellbooksCompat.isLoaded()) {
                    registerCategory(json, "magic");
                }
                if (ArtificeCompat.isLoaded()) {
                    registerCategory(json, "gun");
                }
                assignLists(json);
            }
        } catch (IOException e) {
            Reforgeable.LOGGER.error("Error parsing JSON file");
        }
    }

    private static void assignLists(JsonObject json) {
        WEAPON_QUALITIES = jsonArrayToList(json.getAsJsonArray("weapon_qualities"));
        TOOL_QUALITIES = jsonArrayToList(json.getAsJsonArray("tool_qualities"));
        BOW_QUALITIES = jsonArrayToList(json.getAsJsonArray("bow_qualities"));
        SHIELD_QUALITIES = jsonArrayToList(json.getAsJsonArray("shield_qualities"));
        ROD_QUALITIES = jsonArrayToList(json.getAsJsonArray("rod_qualities"));
        HELMET_QUALITIES = jsonArrayToList(json.getAsJsonArray("helmet_qualities"));
        CHESTPLATE_QUALITIES = jsonArrayToList(json.getAsJsonArray("chestplate_qualities"));
        LEGGINGS_QUALITIES = jsonArrayToList(json.getAsJsonArray("leggings_qualities"));
        BOOTS_QUALITIES = jsonArrayToList(json.getAsJsonArray("boots_qualities"));
        PET_QUALITIES = jsonArrayToList(json.getAsJsonArray("pet_qualities"));
        if (json.has("curio_qualities")) {
            CURIO_QUALITIES = jsonArrayToList(json.getAsJsonArray("curio_qualities"));
        }
        if (json.has("magic_qualities")) {
            MAGIC_QUALITIES = jsonArrayToList(json.getAsJsonArray("magic_qualities"));
        }
        if (json.has("gun_qualities")) {
            GUN_QUALITIES = jsonArrayToList(json.getAsJsonArray("gun_qualities"));
        }
    }

    private static void registerCategory(JsonObject json, String category) {
        List<String> lines = getList(json, category + "_qualities");

        List<Quality> parsedQualities = QualityParser.parseConfigQualities(lines);
        QUALITY_HOLDER.put(category, parsedQualities);
    }

    private static void createDefaultJson() {
        JsonObject json = new JsonObject();
        if (JSON_FILE.exists()) {
            try (FileReader reader = new FileReader(JSON_FILE)) {
                JsonObject existing = GSON.fromJson(reader, JsonObject.class);
                if (existing != null) json = existing;
            } catch (IOException ignored) {}
        }

        boolean hasVersion = json.has("config_version");
        int savedVersion = hasVersion ? json.get("config_version").getAsInt() : CONFIG_VERSION;
        boolean needsUpdate = hasVersion && savedVersion < CONFIG_VERSION;

        json.add("quality_config", getQualityInstructions());

        syncCategory(json, "weapon_qualities", DEFAULT_WEAPON_QUALITIES, needsUpdate);
        syncCategory(json, "tool_qualities", DEFAULT_TOOL_QUALITIES, needsUpdate);
        syncCategory(json, "bow_qualities", DEFAULT_BOW_QUALITIES, needsUpdate);
        syncCategory(json, "shield_qualities", DEFAULT_SHIELD_QUALITIES, needsUpdate);
        syncCategory(json, "rod_qualities", DEFAULT_ROD_QUALITIES, needsUpdate);
        syncCategory(json, "helmet_qualities", DEFAULT_HELMET_QUALITIES, needsUpdate);
        syncCategory(json, "chestplate_qualities", DEFAULT_CHESTPLATE_QUALITIES, needsUpdate);
        syncCategory(json, "leggings_qualities", DEFAULT_LEGGINGS_QUALITIES, needsUpdate);
        syncCategory(json, "boots_qualities", DEFAULT_BOOTS_QUALITIES, needsUpdate);
        syncCategory(json, "pet_qualities", DEFAULT_PET_QUALITIES, needsUpdate);

        if (CuriosCompat.isLoaded()) syncCategory(json, "curio_qualities", DEFAULT_CURIO_QUALITIES, needsUpdate);
        if (SpellbooksCompat.isLoaded()) syncCategory(json, "magic_qualities", DEFAULT_MAGIC_QUALITIES, needsUpdate);
        if (ArtificeCompat.isLoaded()) syncCategory(json, "gun_qualities", DEFAULT_GUN_QUALITIES, needsUpdate);

        if (OvergearedCompat.isLoaded()) {
            OvergearedCompat.addDefaults(json);
        } else {
            OvergearedCompat.removeDefaults(json);
        }

        json.add("operation_config", getOperationInstructions());
        syncCategory(json, "attribute_operations", DEFAULT_ATTRIBUTE_OPERATIONS, needsUpdate);
        json.addProperty("config_version", CONFIG_VERSION);

        try (FileWriter writer = new FileWriter(JSON_FILE)) {
            GSON.toJson(json, writer);
        } catch (IOException e) {
            Reforgeable.LOGGER.error("Failed to write JSON file");
        }
        assignLists(json);
    }

    private static @NotNull JsonArray getQualityInstructions() {
        JsonArray instructions = new JsonArray();
        instructions.add("#================================================================================================#");
        instructions.add("#                                   QUALITY CONFIGURATION                                        #");
        instructions.add("#================================================================================================#");
        instructions.add("#            How the format works exactly for adding or modifying item qualities:                #");
        instructions.add("#          Each quality MUST follow this format, each category must be separated by ';'          #");
        instructions.add("#              \"name ; color ; attribute_modifiers ; weight (optional)\"                        #");
        instructions.add("#                                                                                                #");
        instructions.add("# 1. NAME:        The name of the quality added                                                  #");
        instructions.add("#                                                                                                #");
        instructions.add("# 2. COLOR:       A valid color for the quality, an easy way to find these is here:              #");
        instructions.add("#                 https://htmlcolorcodes.com/minecraft-color-codes/                              #");
        instructions.add("#                 also supports hex color codes in the format '#123456'                          #");
        instructions.add("#                                                                                                #");
        instructions.add("# 3. ATTRIBUTES:  Attributes applied to the qualities, format is 'attribute=value'               #");
        instructions.add("#                 Multiple attributes for the same quality must be separated by commas           #");
        instructions.add("#                 Supports positive and negative stats eg... (0.15) | (-0.1)                     #");
        instructions.add("#                                                                                                #");
        instructions.add("# 4. WEIGHT:      The weight of the quality, weight is a single number, eg... (1) | (5)          #");
        instructions.add("#                 higher weight values mean more common, while lower weight values are more rare #");
        instructions.add("#                 Weight is completely optional, if no weight value is filled it defaults to 10  #");
        instructions.add("#================================================================================================#");
        return instructions;
    }

    private static @NotNull JsonArray getOperationInstructions() {
        JsonArray instructions = new JsonArray();
        instructions.add("#================================================================================================#");
        instructions.add("#                                   OPERATION CONFIGURATION                                      #");
        instructions.add("#================================================================================================#");
        instructions.add("#     How the format works for changing attribute operations for specific attributes:            #");
        instructions.add("#                               \"attribute ; operation\"                                        #");
        instructions.add("#                                                                                                #");
        instructions.add("# 1. ATTRIBUTE:   The name of the attribute, eg... 'minecraft:generic.attack_damage'             #");
        instructions.add("#                                                                                                #");
        instructions.add("# 1. OPERATION:   The attribute operation to apply the the attribute, this will apply across     #");
        instructions.add("#                 the attribute globally for all qualities using that attribute                  #");
        instructions.add("#            Valid operations: 'ADD_VALUE', 'ADD_MULTIPLIED_BASE', 'ADD_MULTIPLIED_TOTAL'        #");
        instructions.add("#                 Defaults to 'ADD_MULTIPLIED_BASE' if no operation is specified                 #");
        instructions.add("#================================================================================================#");
        return instructions;
    }

    private static List<String> getList(JsonObject json, String key) {
        return json.has(key) ? jsonArrayToList(json.getAsJsonArray(key)) : new ArrayList<>();
    }

    public static JsonArray toJsonArray(String[] array) {
        JsonArray jsonArray = new JsonArray();
        for (String element : array) jsonArray.add(element);
        return jsonArray;
    }

    private static List<String> jsonArrayToList(JsonArray array) {
        List<String> list = new ArrayList<>();
        if (array != null) array.forEach(element -> list.add(element.getAsString()));
        return list;
    }

    public static void syncCategory(JsonObject json, String key, String[] defaults, boolean update) {
        if (!json.has(key)) {
            json.add(key, toJsonArray(defaults));
            return;
        }
        if (!update) return;

        JsonArray array = json.getAsJsonArray(key);
        Set<String> existingNames = new HashSet<>();
        for (JsonElement element : array) {
            existingNames.add(getEntryName(element.getAsString()));
        }

        for (String entry : defaults) {
            if (!existingNames.contains(getEntryName(entry))) {
                array.add(entry);
            }
        }
    }

    private static String getEntryName(String entry) {
        int separator = entry.indexOf(';');
        String name = separator > 0 ? entry.substring(0, separator) : entry;
        return name.trim().toLowerCase();
    }

    private static final String[] DEFAULT_WEAPON_QUALITIES= {
            "worthless;DARK_RED;minecraft:generic.attack_damage=-0.1,minecraft:generic.attack_speed=-0.1,minecraft:player.entity_interaction_range=-1.0;8",
            "bulky;DARK_GRAY;minecraft:generic.attack_damage=-0.15,minecraft:generic.attack_speed=-0.15;10",
            "rusted;RED;minecraft:generic.attack_damage=-0.1;10",
            "clumsy;RED;minecraft:generic.attack_speed=-0.1;10",
            "short;RED;minecraft:player.entity_interaction_range=-1.0;10",
            "broad;YELLOW;minecraft:generic.attack_damage=0.1,minecraft:generic.attack_speed=-0.1,minecraft:player.entity_interaction_range=-0.5;10",
            "thin;YELLOW;minecraft:generic.attack_speed=0.1,minecraft:generic.attack_damage=-0.05;10",
            "pokey;YELLOW;minecraft:generic.attack_damage=0.1,minecraft:generic.attack_speed=-0.1;10",
            "vicious;YELLOW;minecraft:generic.attack_damage=0.15,minecraft:player.entity_interaction_range=-0.5;10",
            "long;BLUE;minecraft:player.entity_interaction_range=0.5;10",
            "sharp;BLUE;minecraft:generic.attack_damage=0.15;10",
            "keen;BLUE;minecraft:generic.attack_damage=0.1,minecraft:generic.attack_speed=0.1;10",
            "sweeping;AQUA;minecraft:generic.attack_speed=0.2,minecraft:player.entity_interaction_range=0.5;10",
            "strong;AQUA;minecraft:generic.attack_damage=0.15,minecraft:generic.attack_knockback=0.5;10",
            "agile;AQUA;minecraft:generic.attack_speed=0.15,minecraft:player.entity_interaction_range=0.5;10",
            "legendary;LIGHT_PURPLE;minecraft:generic.attack_damage=0.15,minecraft:generic.attack_speed=0.1,minecraft:player.entity_interaction_range=0.5;5",
            "ancient;GOLD;minecraft:generic.attack_damage=0.30,minecraft:generic.attack_speed=0.15,minecraft:player.entity_interaction_range=0.5;0"
    };

    private static final String[] DEFAULT_TOOL_QUALITIES = {
            "terrible;DARK_RED;minecraft:generic.attack_speed=-0.1,apothecary:dig_speed=-0.1,minecraft:player.block_interaction_range=-1.0;8",
            "broken;DARK_GRAY;apothecary:dig_speed=-0.15,minecraft:player.block_interaction_range=-0.5;10",
            "bulky;DARK_GRAY;apothecary:dig_speed=-0.15,minecraft:generic.attack_speed=-0.15;10",
            "rusted;RED;apothecary:dig_speed=-0.05,minecraft:generic.attack_damage=-0.05;10",
            "clumsy;RED;apothecary:dig_speed=-0.1,minecraft:generic.attack_speed=-0.1;10",
            "chipped;RED;minecraft:generic.attack_damage=-0.1,minecraft:generic.attack_speed=-0.1;10",
            "small;RED;minecraft:player.block_interaction_range=-1.0;10",
            "massive;BLUE;minecraft:player.block_interaction_range=1.0;10",
            "nimble;BLUE;apothecary:dig_speed=0.05;10",
            "quick;BLUE;apothecary:dig_speed=0.1;10",
            "graceful;AQUA;minecraft:generic.attack_speed=0.1,apothecary:dig_speed=0.1;10",
            "light;AQUA;minecraft:generic.attack_speed=0.1,apothecary:dig_speed=0.1;10",
            "legendary;LIGHT_PURPLE;apothecary:dig_speed=0.15,minecraft:generic.attack_speed=0.1,minecraft:player.block_interaction_range=0.5;5",
            "ancient;GOLD;apothecary:dig_speed=0.30,minecraft:generic.attack_speed=0.15,minecraft:player.block_interaction_range=0.5;0"
    };

    private static final String[] DEFAULT_BOW_QUALITIES = {
            "awful;DARK_RED;apothecary:projectile_damage=-0.15,apothecary:draw_speed=-0.1,apothecary:projectile_velocity=-0.1;8",
            "shoddy;DARK_GRAY;apothecary:projectile_damage=-0.1,apothecary:projectile_velocity=-0.1;10",
            "awkward;RED;apothecary:projectile_damage=-0.1;10",
            "lethargic;RED;apothecary:draw_speed=-0.1;10",
            "frenzying;YELLOW;apothecary:draw_speed=0.10,apothecary:projectile_damage=-0.15;10",
            "staunch;YELLOW;apothecary:projectile_damage=0.10,apothecary:projectile_velocity=-0.15;10",
            "deadly;BLUE;apothecary:projectile_damage=0.05;10",
            "hasty;BLUE;apothecary:draw_speed=0.05;10",
            "powerful;AQUA;apothecary:projectile_damage=0.1,apothecary:projectile_velocity=0.05;10",
            "rapid;AQUA;apothecary:draw_speed=0.1,apothecary:projectile_velocity=0.1;10",
            "unreal;LIGHT_PURPLE;apothecary:projectile_damage=0.15,apothecary:draw_speed=0.1,apothecary:projectile_velocity=0.1;5",
            "ancient;GOLD;apothecary:projectile_damage=0.30,apothecary:draw_speed=0.15,apothecary:projectile_velocity=0.15;0"
    };

    private static final String[] DEFAULT_SHIELD_QUALITIES = {
            "worthless;DARK_RED;minecraft:generic.armor=-1.0,minecraft:generic.movement_speed=-0.1;8",
            "heavy;RED;minecraft:generic.movement_speed=-0.1;10",
            "thick;YELLOW;minecraft:generic.armor=0.5,minecraft:generic.movement_speed=-0.05;10",
            "protective;BLUE;minecraft:generic.armor=0.5;10",
            "arcane;BLUE;apothecary:magic_shielding=1.0;10",
            "solid;BLUE;minecraft:generic.knockback_resistance=0.5;10",
            "light;AQUA;minecraft:generic.movement_speed=0.1;10",
            "legendary;LIGHT_PURPLE;minecraft:generic.armor=0.5,minecraft:generic.knockback_resistance=0.5,apothecary:magic_shielding=1.0;5",
            "ancient;GOLD;minecraft:generic.armor=1.0,minecraft:generic.knockback_resistance=1.0,minecraft:generic.movement_speed=0.1;0"
    };

    private static final String[] DEFAULT_ROD_QUALITIES = {
            "unlucky;RED;minecraft:generic.luck=-0.5;10",
            "lucky;AQUA;minecraft:generic.luck=0.5;8",
            "ancient;GOLD;minecraft:generic.luck=1.0;0"
    };

    private static final String[] DEFAULT_HELMET_QUALITIES = {
            "crumbling;DARK_RED;minecraft:generic.armor=-1.5,minecraft:generic.armor_toughness=-1.0,apothecary:magic_shielding=-1.0;8",
            "dented;DARK_GRAY;minecraft:generic.armor=-1.0;10",
            "heavy;RED;minecraft:generic.movement_speed=-0.1;10",
            "thick;YELLOW;minecraft:generic.armor=0.5,minecraft:generic.movement_speed=-0.05;10",
            "tough;BLUE;minecraft:generic.armor_toughness=1.0;10",
            "protective;BLUE;minecraft:generic.armor=0.5;10",
            "arcane;BLUE;apothecary:magic_shielding=1.0;10",
            "lucky;AQUA;minecraft:generic.luck=0.5;10",
            "masterful;LIGHT_PURPLE;minecraft:generic.armor=0.5,minecraft:generic.armor_toughness=1.0,minecraft:generic.luck=0.5;5",
            "ancient;GOLD;minecraft:generic.armor=1.0,minecraft:generic.armor_toughness=1.5,minecraft:generic.luck=1.0;0",
    };
    private static final String[] DEFAULT_CHESTPLATE_QUALITIES = {
            "crumbling;DARK_RED;minecraft:generic.armor=-1.5,minecraft:generic.armor_toughness=-1.0,apothecary:magic_shielding=-1.0;8",
            "cumbersome;DARK_GRAY;minecraft:generic.attack_speed=-0.1,apothecary:dig_speed=-0.1;10",
            "dented;DARK_GRAY;minecraft:generic.armor=-1.0;10",
            "heavy;RED;minecraft:generic.movement_speed=-0.1;10",
            "thick;YELLOW;minecraft:generic.armor=0.5,minecraft:generic.movement_speed=-0.05;10",
            "tough;BLUE;minecraft:generic.armor_toughness=1.0;10",
            "protective;BLUE;minecraft:generic.armor=0.5;10",
            "arcane;BLUE;apothecary:magic_shielding=1.0;10",
            "solid;BLUE;minecraft:generic.knockback_resistance=0.5;10",
            "masterful;LIGHT_PURPLE;minecraft:generic.armor=0.5,minecraft:generic.armor_toughness=1.0,minecraft:generic.knockback_resistance=0.5;5",
            "ancient;GOLD;minecraft:generic.armor=1.0,minecraft:generic.armor_toughness=1.5,minecraft:generic.knockback_resistance=1.0;0"
    };

    private static final String[] DEFAULT_LEGGINGS_QUALITIES = {
            "crumbling;DARK_RED;minecraft:generic.armor=-1.5,minecraft:generic.armor_toughness=-1.0,apothecary:magic_shielding=-1.0;8",
            "dented;DARK_GRAY;minecraft:generic.armor=-1.0;10",
            "heavy;RED;minecraft:generic.movement_speed=-0.1;10",
            "thick;YELLOW;minecraft:generic.armor=0.5,minecraft:generic.movement_speed=-0.05;10",
            "tough;BLUE;minecraft:generic.armor_toughness=1.0;10",
            "protective;BLUE;minecraft:generic.armor=0.5;10",
            "arcane;BLUE;apothecary:magic_shielding=1.0;10",
            "springy;BLUE;apothecary:jump_height=0.5;10",
            "masterful;LIGHT_PURPLE;minecraft:generic.armor=0.5,minecraft:generic.armor_toughness=1.0,apothecary:jump_height=0.5;5",
            "ancient;GOLD;minecraft:generic.armor=1.0,minecraft:generic.armor_toughness=1.5,apothecary:jump_height=1.0;0"
    };

    private static final String[] DEFAULT_BOOTS_QUALITIES = {
            "crumbling;DARK_RED;minecraft:generic.armor=-1.5,minecraft:generic.armor_toughness=-1.0,apothecary:magic_shielding=-1;8",
            "dented;DARK_GRAY;minecraft:generic.armor=-1.0;10",
            "heavy;RED;minecraft:generic.movement_speed=-0.1;10",
            "thick;YELLOW;minecraft:generic.armor=0.5,minecraft:generic.movement_speed=-0.05;10",
            "tough;BLUE;minecraft:generic.armor_toughness=1.0;10",
            "protective;BLUE;minecraft:generic.armor=0.5;10",
            "arcane;BLUE;apothecary:magic_shielding=1.0;10",
            "tall;BLUE;minecraft:generic.step_height=0.5;10",
            "speedy;BLUE;minecraft:generic.movement_speed=0.1;10",
            "masterful;LIGHT_PURPLE;minecraft:generic.armor=0.5,minecraft:generic.armor_toughness=1.0,minecraft:generic.movement_speed=0.1,minecraft:generic.step_height=0.5;5",
            "ancient;GOLD;minecraft:generic.armor=1.0,minecraft:generic.armor_toughness=1.5,minecraft:generic.movement_speed=0.15,minecraft:generic.step_height=0.5;0"
    };

    private static final String[] DEFAULT_PET_QUALITIES = {
            "crumbling;DARK_RED;minecraft:generic.armor=-2.0,apothecary:magic_shielding=-1.0;8",
            "dented;DARK_GRAY;minecraft:generic.armor=-1.0;10",
            "heavy;RED;minecraft:generic.movement_speed=-0.1;10",
            "thick;YELLOW;minecraft:generic.armor=2.0,minecraft:generic.movement_speed=-0.1;10",
            "protective;BLUE;minecraft:generic.armor=2.0;10",
            "arcane;BLUE;apothecary:magic_shielding=1.0;10",
            "speedy;BLUE;minecraft:generic.movement_speed=0.1;10",
            "masterful;LIGHT_PURPLE;minecraft:generic.armor=2.0,minecraft:generic.movement_speed=0.1;5",
            "ancient;GOLD;minecraft:generic.armor=4.0,minecraft:generic.armor_toughness=2.0,minecraft:generic.movement_speed=0.1;0"
    };

    private static final String[] DEFAULT_CURIO_QUALITIES = {
            "horrible;DARK_GRAY;minecraft:generic.attack_damage=-0.05,apothecary:magic_damage=-0.05,apothecary:projectile_damage=-0.05;8",
            "clunky;DARK_GRAY;minecraft:generic.movement_speed=-0.05,minecraft:generic.attack_speed=-0.05,apothecary:dig_speed=-0.05;8",
            "unlucky;RED;minecraft:generic.luck=-0.2;10",
            "lucky;BLUE;minecraft:generic.luck=0.2;10",
            "healthy;BLUE;minecraft:generic.max_health=2.0;10",
            "armored;BLUE;apothecary:damage_resistance=0.03;10",
            "speedy;BLUE;minecraft:generic.movement_speed=0.05;10",
            "springy;BLUE;apothecary:jump_height=0.5;10",
            "prospecting;BLUE;apothecary:dig_speed=0.03;10",
            "flailing;BLUE;minecraft:generic.attack_speed=0.03;10",
            "flurrying;BLUE;apothecary:draw_speed=0.03;10",
            "arcane;BLUE;apothecary:magic_shielding=1.0;10",
            "aiming;BLUE;apothecary:projectile_damage=0.03;10",
            "focusing;BLUE;apothecary:magic_damage=0.03;10",
            "strengthening;BLUE;minecraft:generic.attack_damage=0.03;10",
            "superior;BLUE;apothecary:damage_multiplier=0.03;10",
            "mystic;AQUA;apothecary:magic_damage=0.03,apothecary:magic_shielding=1.0;10",
            "graceful;AQUA;minecraft:generic.attack_speed=0.03,apothecary:dig_speed=0.03;10",
            "athletic;AQUA;minecraft:generic.movement_speed=0.05,apothecary:jump_height=0.5;10",
            "punishing;LIGHT_PURPLE;minecraft:generic.attack_damage=0.03,apothecary:magic_damage=0.03,apothecary:projectile_damage=0.03;5",
            "undying;LIGHT_PURPLE;minecraft:generic.max_health=2.0,apothecary:damage_resistance=0.03,apothecary:magic_shielding=1.0;5",
            "ancient;GOLD;minecraft:generic.max_health=4.0,apothecary:damage_resistance=0.05,apothecary:damage_multiplier=0.03;0"
    };

    private static final String[] DEFAULT_MAGIC_QUALITIES = {
            "ignorant;DARK_RED;irons_spellbooks:spell_power=-0.15,irons_spellbooks:cooldown_reduction=-0.1,irons_spellbooks:mana_regen=-0.1;8",
            "deranged;DARK_GRAY;irons_spellbooks:cooldown_reduction=-0.15,irons_spellbooks:mana_regen=-0.15;10",
            "inept;RED;irons_spellbooks:mana_regen=-0.1;10",
            "drained;RED;irons_spellbooks:spell_power=-0.1;10",
            "sluggish;RED;irons_spellbooks:cooldown_reduction=-0.1;10",
            "taboo;YELLOW;irons_spellbooks:mana_regen=0.1,irons_spellbooks:spell_power=-0.1;10",
            "intense;YELLOW;irons_spellbooks:spell_power=0.15,irons_spellbooks:cooldown_reduction=-0.1;10",
            "adept;BLUE;irons_spellbooks:mana_regen=0.1;10",
            "arcane;BLUE;irons_spellbooks:spell_power=0.1;10",
            "manic;BLUE;irons_spellbooks:cooldown_reduction=0.1;10",
            "necrotic;BLUE;irons_spellbooks:summon_damage=0.1;10",
            "enchanted;AQUA;irons_spellbooks:spell_power=0.1,irons_spellbooks:mana_regen=0.1;10",
            "celestial;AQUA;irons_spellbooks:spell_power=0.1,irons_spellbooks:cooldown_reduction=0.1;10",
            "mythical;LIGHT_PURPLE;irons_spellbooks:spell_power=0.15,irons_spellbooks:cooldown_reduction=0.1,irons_spellbooks:mana_regen=0.1;5",
            "ancient;GOLD;irons_spellbooks:spell_power=0.30,irons_spellbooks:cooldown_reduction=0.15,irons_spellbooks:mana_regen=0.15;0"
    };

    private static final String[] DEFAULT_GUN_QUALITIES = {
            "awful;DARK_RED;irons_artifice:damage=-0.15,irons_artifice:fire_rate=-0.1,irons_artifice:reload_speed_multiplier=-0.1;8",
            "shoddy;DARK_GRAY;irons_artifice:damage=-0.1,irons_artifice:reload_speed_multiplier=-0.1;10",
            "awkward;RED;irons_artifice:damage=-0.1;10",
            "lethargic;RED;irons_artifice:fire_rate=-0.1;10",
            "frenzying;YELLOW;irons_artifice:fire_rate=0.10,irons_artifice:damage=-0.15;10",
            "staunch;YELLOW;irons_artifice:damage=0.10,irons_artifice:reload_speed_multiplier=-0.15;10",
            "deadly;BLUE;irons_artifice:damage=0.05;10",
            "hasty;BLUE;irons_artifice:fire_rate=0.05;10",
            "powerful;AQUA;irons_artifice:damage=0.1,irons_artifice:reload_speed_multiplier=0.05;10",
            "rapid;AQUA;irons_artifice:fire_rate=0.1,irons_artifice:reload_speed_multiplier=0.1;10",
            "unreal;LIGHT_PURPLE;irons_artifice:damage=0.15,irons_artifice:fire_rate=0.1,irons_artifice:reload_speed_multiplier=0.1;5",
            "ancient;GOLD;irons_artifice:damage=0.30,irons_artifice:fire_rate=0.15,irons_artifice:reload_speed_multiplier=0.15;0"
    };

    private static final String[] DEFAULT_ATTRIBUTE_OPERATIONS = {
            "minecraft:generic.movement_speed;ADD_MULTIPLIED_BASE",
            "minecraft:generic.attack_damage;ADD_MULTIPLIED_BASE",
            "minecraft:generic.attack_speed;ADD_MULTIPLIED_BASE",
            "minecraft:generic.armor;ADD_VALUE",
            "minecraft:generic.armor_toughness;ADD_VALUE",
            "minecraft:generic.luck;ADD_VALUE",
            "minecraft:generic.max_health;ADD_VALUE",
            "minecraft:generic.attack_knockback;ADD_VALUE",
            "minecraft:generic.knockback_resistance;ADD_VALUE",
            "minecraft:generic.step_height;ADD_VALUE",
            "minecraft:player.entity_interaction_range;ADD_VALUE",
            "minecraft:player.block_interaction_range;ADD_VALUE",
            "apothecary:damage_resistance;ADD_MULTIPLIED_BASE",
            "apothecary:damage_multiplier;ADD_MULTIPLIED_BASE",
            "apothecary:dig_speed;ADD_MULTIPLIED_BASE",
            "apothecary:jump_height;ADD_VALUE",
            "apothecary:magic_shielding;ADD_VALUE",
            "apothecary:projectile_damage;ADD_MULTIPLIED_BASE",
            "apothecary:magic_damage;ADD_MULTIPLIED_BASE"
    };
}
