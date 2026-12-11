package net.gobies.reforgeable.compat.overgeared;

import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import net.gobies.reforgeable.config.CommonConfig;
import net.gobies.reforgeable.config.QualityConfig;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.ModList;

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
        if (stack.isEmpty() || !stack.hasTag()) return false;
        String quality = null;
        if (stack.getTag() != null) {
            quality = stack.getTag().getString("ForgingQuality");
        }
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
            Map.entry("weapon_qualities", "flawless;#B8F2E6;minecraft:generic.attack_damage=0.2,minecraft:generic.attack_speed=0.125,forge:entity_reach=0.5;3"),
            Map.entry("tool_qualities", "flawless;#B8F2E6;apothecary:dig_speed=0.2,minecraft:generic.attack_speed=0.125,forge:block_reach=0.5;3"),
            Map.entry("bow_qualities", "flawless;#B8F2E6;apothecary:projectile_damage=0.2,apothecary:draw_speed=0.125,apothecary:projectile_velocity=0.125;3"),
            Map.entry("shield_qualities", "flawless;#B8F2E6;minecraft:generic.armor=0.75,minecraft:generic.knockback_resistance=0.75,apothecary:magic_shielding=1.0;3"),
            Map.entry("rod_qualities", "flawless;#B8F2E6;minecraft:generic.luck=0.75;3"),
            Map.entry("helmet_qualities", "flawless;#B8F2E6;minecraft:generic.armor=0.75,minecraft:generic.armor_toughness=1.25,minecraft:generic.luck=0.75;3"),
            Map.entry("chestplate_qualities", "flawless;#B8F2E6;minecraft:generic.armor=0.75,minecraft:generic.armor_toughness=1.25,minecraft:generic.knockback_resistance=0.75;5"),
            Map.entry("leggings_qualities", "flawless;#B8F2E6;minecraft:generic.armor=0.75,minecraft:generic.armor_toughness=1.25,apothecary:jump_height=0.75;3"),
            Map.entry("boots_qualities", "flawless;#B8F2E6;minecraft:generic.armor=0.75,minecraft:generic.armor_toughness=1.25,minecraft:generic.movement_speed=0.125,forge:step_height_addition=0.75;3"),
            Map.entry("pet_qualities", "flawless;#B8F2E6;minecraft:generic.armor=3.0,minecraft:generic.movement_speed=0.15;3"),
            Map.entry("curio_qualities", "flawless;#B8F2E6;minecraft:generic.max_health=3.0,apothecary:damage_resistance=0.04,apothecary:magic_shielding=1.0;3"),
            Map.entry("gun_qualities", "flawless;#B8F2E6;irons_artifice:damage=0.2,irons_artifice:fire_rate=0.125,irons_artifice:reload_speed_multiplier=0.125;3")
    );
}