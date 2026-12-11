package net.gobies.reforgeable.config;

import net.gobies.reforgeable.Reforgeable;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

@Mod.EventBusSubscriber(modid = Reforgeable.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class CommonConfig {

    public static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();
    public static final ForgeConfigSpec SPEC;

    public static ForgeConfigSpec.ConfigValue<Boolean> ENABLE_DEBUG;
    public static ForgeConfigSpec.ConfigValue<Double> NO_QUALITY_CHANCE;
    public static ForgeConfigSpec.ConfigValue<String> GLOBAL_REFORGE_MATERIAL;
    public static ForgeConfigSpec.ConfigValue<Integer> QUALITY_UPDATE_RATE;
    public static ForgeConfigSpec.ConfigValue<List<? extends String>> REFORGE_MATERIALS;
    public static ForgeConfigSpec.ConfigValue<Boolean> ENABLE_ANTI_SKIP;
    public static ForgeConfigSpec.ConfigValue<Integer> ANTI_SKIP_DURATION;
    public static ForgeConfigSpec.ConfigValue<Boolean> RARE_SOUND;
    public static ForgeConfigSpec.ConfigValue<Integer> MAX_WEIGHT;
    public static ForgeConfigSpec.ConfigValue<Double> LUCK_SCALE;
    public static ForgeConfigSpec.ConfigValue<List<? extends String>> QUALITY_LOOT_TABLES;

    public static ForgeConfigSpec.ConfigValue<Double> TREASURE_CHANCE;
    public static ForgeConfigSpec.ConfigValue<Double> TREASURE_LUCK_FACTOR;
    public static ForgeConfigSpec.ConfigValue<List<? extends String>> TREASURE_LOOT_TABLES;

    public static ForgeConfigSpec.ConfigValue<List<? extends String>> ADDITIONAL_SHIELD_QUALITIES;
    public static ForgeConfigSpec.ConfigValue<List<? extends String>> ADDITIONAL_PET_QUALITIES;
    public static ForgeConfigSpec.ConfigValue<List<? extends String>> ADDITIONAL_WEAPON_QUALITIES;
    public static ForgeConfigSpec.ConfigValue<List<? extends String>> ADDITIONAL_TOOL_QUALITIES;
    public static ForgeConfigSpec.ConfigValue<List<? extends String>> ADDITIONAL_BOW_QUALITIES;
    public static ForgeConfigSpec.ConfigValue<List<? extends String>> ADDITIONAL_ROD_QUALITIES;
    public static ForgeConfigSpec.ConfigValue<List<? extends String>> ADDITIONAL_CURIO_QUALITIES;
    public static ForgeConfigSpec.ConfigValue<List<? extends String>> BLACKLIST_QUALITIES;

    public static ForgeConfigSpec.ConfigValue<Boolean> MODIFIER_BOOKS_CREATIVE_TAB;
    public static ForgeConfigSpec.ConfigValue<Double> MODIFIER_BOOKS_LOOT_CHANCE;

    public static ForgeConfigSpec.ConfigValue<Boolean> ENABLE_REFORGER;
    public static ForgeConfigSpec.ConfigValue<Boolean> ENABLE_MODIFIER_RESTOCK;
    public static ForgeConfigSpec.ConfigValue<Boolean> ALLOW_TREASURE_TRADES;
    public static ForgeConfigSpec.ConfigValue<Boolean> ALLOW_SPECIAL_TRADES;
    public static ForgeConfigSpec.ConfigValue<Boolean> REFORGER_STRUCTURES;
    public static ForgeConfigSpec.ConfigValue<Integer> REFORGER_STRUCTURE_WEIGHT;

    public static ForgeConfigSpec.ConfigValue<Boolean> JEI_COMPAT;
    public static ForgeConfigSpec.ConfigValue<Boolean> OVERGEARED_COMPAT;
    public static ForgeConfigSpec.ConfigValue<Boolean> CURIO_QUALITIES;
    public static ForgeConfigSpec.ConfigValue<Boolean> STAFF_QUALITIES;
    public static ForgeConfigSpec.ConfigValue<Boolean> SPELLBOOK_QUALITIES;
    public static ForgeConfigSpec.ConfigValue<Boolean> GUN_QUALITIES;

    static {
        BUILDER.push("General");
        ENABLE_DEBUG = BUILDER.comment("Enable debugging").define("Debug", false);
        NO_QUALITY_CHANCE = BUILDER.comment("Chance that items do not receive a quality, higher values makes qualities rarer").defineInRange("Normal_Chance", 0.5, 0.0, 1.0);
        GLOBAL_REFORGE_MATERIAL = BUILDER.comment("Item used to globally reforge any items").define("Material", "minecraft:nether_star");
        QUALITY_UPDATE_RATE = BUILDER.comment("The rate at which items are checked for qualities in ticks, lower values may cause performance issues").define("Update_Rate", 20);
        REFORGE_MATERIALS = BUILDER.comment("List of materials that are used to reforge specific items, supports tags (e.g., minecraft:trident=minecraft:iron_ingot, #forge:tools/shields=minecraft:iron_ingot etc...)").defineList("Reforge_Materials", List.of(), s -> s instanceof String);
        ENABLE_ANTI_SKIP = BUILDER.comment("Enable anti skip, makes the reforging button not work for a very short duration after getting the lowest weighted quality").define("Enable_Anti_Skip", true);
        ANTI_SKIP_DURATION = BUILDER.comment("The time that the anti skip lasts for to prevent accidentally skipping desired qualities").define("Anti_Skip_Duration", 10);
        RARE_SOUND = BUILDER.comment("Play an extra sound effect when landing a rare quality in the reforging station").define("Rare_Sound", true);
        MAX_WEIGHT = BUILDER.comment("Max weight at which a quality is considered one of the 'best' qualities, used in anti skip and luck factor, any value less than or equal to this weight is qualified").define("Max_Weight", 5);
        LUCK_SCALE = BUILDER.comment("The luck factor of qualities in percentage, the chance increase per luck changes dynamically based on how many qualities the item has,  set to 0 to disable").defineInRange("Luck_Scale", 0.02, 0.0, 0.25);
        QUALITY_LOOT_TABLES = BUILDER.comment("Loot table paths allowed to roll qualities (e.g., modid:loot_path) or this can be more specific (e.g., modid:loot_path:loot_table)").defineListAllowEmpty(
                List.of("Loot_Table_Paths"),
                () -> List.of("chests/", "chest/", "entities/", "entity/", "gameplay/fishing", "fishing/", "archaeology/"),
                entry -> entry instanceof String);
        BUILDER.pop();

        BUILDER.push("Treasure");
        TREASURE_CHANCE = BUILDER.comment("Chance to find a treasure quality in loot (weight 0 qualities)").defineInRange("Treasure_Chance", 0.01, 0.0, 1.0);
        TREASURE_LUCK_FACTOR = BUILDER.comment("Chance to find a treasure quality in loot").defineInRange("Treasure_Luck_Factor", 0.005, 0.0, 1.0);
        TREASURE_LOOT_TABLES = BUILDER.comment("Loot table paths allowed to roll treasure qualities (e.g., modid:loot_path) or this can be more specific (e.g., modid:loot_path:loot_table)").defineListAllowEmpty(
                List.of("Loot_Table_Paths"),
                () -> List.of("chests/", "chest/", "gameplay/fishing", "fishing/", "archaeology/"),
                entry -> entry instanceof String);
        BUILDER.pop();

        BUILDER.comment("Supports item ids or item tags eg... #forge:shields, 'minecraft:trident'").push("Item_Lists");
        ADDITIONAL_SHIELD_QUALITIES = BUILDER.comment("List of items that should be considered as shields").defineList("Additional_Shields", List.of(), s -> s instanceof String);
        ADDITIONAL_PET_QUALITIES = BUILDER.comment("List of items that should be considered as pet armor").defineList("Additional_Pet_Armors", List.of(), s -> s instanceof String);
        ADDITIONAL_WEAPON_QUALITIES = BUILDER.comment("List of items that should be considered as weapons").defineList("Additional_Weapons", List.of(), s -> s instanceof String);
        ADDITIONAL_TOOL_QUALITIES = BUILDER.comment("List of items that should be considered as tools").defineList("Additional_Tools", List.of(), s -> s instanceof String);
        ADDITIONAL_BOW_QUALITIES = BUILDER.comment("List of items that should be considered as bows").defineList("Additional_Bows", List.of(), s -> s instanceof String);
        ADDITIONAL_ROD_QUALITIES = BUILDER.comment("List of items that should be considered as fishing rods").defineList("Additional_Rods", List.of(), s -> s instanceof String);
        ADDITIONAL_CURIO_QUALITIES = BUILDER.comment("List of items that should be considered as curios").defineList("Additional_Curios", List.of(), s -> s instanceof String);
        BLACKLIST_QUALITIES = BUILDER.comment("List of items that are never able to receive qualities").defineList("Blacklist_Qualities", List.of(), s -> s instanceof String);
        BUILDER.pop();

        BUILDER.push("Modifier_Books");
        MODIFIER_BOOKS_CREATIVE_TAB = BUILDER.comment("Enable modifier books displaying in creative tab").define("Creative_Tab", false);
        MODIFIER_BOOKS_LOOT_CHANCE = BUILDER.comment("Chance to find modifier books in chests in percentage, default = 0.0%").define("Loot_Chance", 0.0);
        BUILDER.pop();

        BUILDER.push("Villager");
        ENABLE_REFORGER = BUILDER.comment("Enable the reforger villager").define("Enable_Reforger", true);
        ENABLE_MODIFIER_RESTOCK = BUILDER.comment("Enable modifier books being restocked into different qualities").define("Modifier_Restock", true);
        ALLOW_TREASURE_TRADES = BUILDER.comment("Allow reforger villagers rarely selling treasure modifier books").define("Treasure_Trades", true);
        ALLOW_SPECIAL_TRADES = BUILDER.comment("Allow negative weighted qualities to be sold from reforgers (have same rarity as treasure)").define("Special_Trades", false);
        REFORGER_STRUCTURES = BUILDER.comment("Enable reforger structures spawning in villages").define("Reforger_Structures", true);
        REFORGER_STRUCTURE_WEIGHT = BUILDER.comment("Weight of the reforger structures spawning in villages").define("Reforger_Structure_Weight", 2);
        BUILDER.pop();

        BUILDER.push("Compat");
        JEI_COMPAT = BUILDER.comment("Enable jei compat").define("Jei_Compat", true);
        OVERGEARED_COMPAT = BUILDER.comment("Enable overgeared compat").define("Overgeared_Compat", true);
        CURIO_QUALITIES = BUILDER.comment("Enable curios having their own custom qualities").define("Curio_Qualities", true);
        STAFF_QUALITIES = BUILDER.comment("Enable staffs from irons spellbooks having their own custom qualities").define("Staff_Qualities", true);
        GUN_QUALITIES = BUILDER.comment("Enable guns from irons artifice having their own custom qualities").define("Gun_Qualities", true);
        SPELLBOOK_QUALITIES = BUILDER.comment("Enable spellbooks from irons spellbooks having their own custom qualities").define("Spellbook_Qualities", true);
        BUILDER.pop();

        SPEC = BUILDER.build();
    }
}