package net.gobies.reforgeable.compat.overgeared;

import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import net.gobies.reforgeable.config.CommonConfig;
import net.gobies.reforgeable.config.QualityConfig;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.fml.ModList;

import java.util.Map;

public class OvergearedCompat {

    private static Boolean isOvergearedLoaded = null;
    private static final String perfect = "perfect";
    private static final String masterwork = "master";

    public static boolean isLoaded() {
        if (isOvergearedLoaded == null) {
            isOvergearedLoaded = ModList.get().isLoaded("overgeared");
        }
        return isOvergearedLoaded && CommonConfig.OVERGEARED_COMPAT.get();
    }

    public static boolean isPerfectOrMaster(ItemStack stack) {
        if (stack.isEmpty()) return false;

        CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
        if (customData != null && customData.copyTag().getBoolean("reforgeable_jei")) {
            return true;
        }

        DataComponentType<?> component = BuiltInRegistries.DATA_COMPONENT_TYPE.get(ResourceLocation.fromNamespaceAndPath("overgeared", "forging_quality"));
        if (component == null) return false;

        Object value = stack.get(component);
        if (value == null) return false;

        String quality = value instanceof Enum<?> e ? e.name() : value.toString();
        return perfect.equalsIgnoreCase(quality) || masterwork.equalsIgnoreCase(quality);
    }

    public static void addDefaults(JsonObject json) {
        for (Map.Entry<String, String> entry : DEFAULT_QUALITIES.entrySet()) {
            if (json.has(entry.getKey())) {
                QualityConfig.syncCategory(json, entry.getKey(), new String[]{entry.getValue()}, true);
            }
        }
    }

    public static void removeDefaults(JsonObject json) {
        for (Map.Entry<String, String> entry : DEFAULT_QUALITIES.entrySet()) {
            if (json.has(entry.getKey())) {
                json.getAsJsonArray(entry.getKey()).remove(new JsonPrimitive(entry.getValue()));
            }
        }
    }

    private static final Map<String, String> DEFAULT_QUALITIES = Map.ofEntries(
            Map.entry("weapon_qualities", "flawless;#B8F2E6;minecraft:generic.attack_damage=0.2,minecraft:generic.attack_speed=0.15,minecraft:player.entity_interaction_range=0.5;3"),
            Map.entry("tool_qualities", "flawless;#B8F2E6;apothecary:dig_speed=0.2,minecraft:generic.attack_speed=0.15,minecraft:player.block_interaction_range=0.5;3"),
            Map.entry("bow_qualities", "flawless;#B8F2E6;apothecary:projectile_damage=0.2,apothecary:draw_speed=0.15,apothecary:projectile_velocity=0.15;3"),
            Map.entry("shield_qualities", "flawless;#B8F2E6;minecraft:generic.armor=1.0,minecraft:generic.knockback_resistance=0.5,apothecary:magic_shielding=1.0;3"),
            Map.entry("rod_qualities", "flawless;#B8F2E6;minecraft:generic.luck=0.75;3"),
            Map.entry("helmet_qualities", "flawless;#B8F2E6;minecraft:generic.armor=1.0,minecraft:generic.armor_toughness=1.0,minecraft:generic.luck=0.75;3"),
            Map.entry("chestplate_qualities", "flawless;#B8F2E6;minecraft:generic.armor=1.0,minecraft:generic.armor_toughness=1.0,minecraft:generic.knockback_resistance=0.5;5"),
            Map.entry("leggings_qualities", "flawless;#B8F2E6;minecraft:generic.armor=1.0,minecraft:generic.armor_toughness=1.0,apothecary:jump_height=0.5;3"),
            Map.entry("boots_qualities", "flawless;#B8F2E6;minecraft:generic.armor=1.0,minecraft:generic.armor_toughness=1.0,minecraft:generic.movement_speed=0.10,minecraft:generic.step_height=0.5;3"),
            Map.entry("pet_qualities", "flawless;#B8F2E6;minecraft:generic.armor=3.0,minecraft:generic.movement_speed=0.15;3"),
            Map.entry("curio_qualities", "flawless;#B8F2E6;minecraft:generic.max_health=3.0,apothecary:damage_resistance=0.04,apothecary:magic_shielding=1.0;3"),
            Map.entry("gun_qualities", "flawless;#B8F2E6;irons_artifice:damage=0.2,irons_artifice:fire_rate=0.15,irons_artifice:reload_speed_multiplier=0.15;3")
    );
}