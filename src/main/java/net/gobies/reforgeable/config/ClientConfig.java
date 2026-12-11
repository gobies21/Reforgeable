package net.gobies.reforgeable.config;

import net.gobies.reforgeable.Reforgeable;
import net.gobies.reforgeable.client.TooltipStyle;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Reforgeable.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ClientConfig {

    public static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();
    public static final ForgeConfigSpec SPEC;

    public static ForgeConfigSpec.ConfigValue<Boolean> MATERIAL_HINTS;
    public static ForgeConfigSpec.ConfigValue<Boolean> MATERIAL_HINT_NAMES;
    public static ForgeConfigSpec.EnumValue<TooltipStyle> TOOLTIP_STYLE;

    static {
        MATERIAL_HINTS = BUILDER.comment("Show hints on the reforging stations material slot").define("Material_Hints", true);
        MATERIAL_HINT_NAMES = BUILDER.comment("Display the name of hint items when hovering over them").define("Hint_Names", false);
        TOOLTIP_STYLE = BUILDER.comment("The style of quality tooltips (Default = normal tooltips)... (Merged = qualities in item display name, with modifiers merged if possible)... (Terraria = qualities in item display name, with green & red stat tooltips)").defineEnum("Tooltip_Styles", TooltipStyle.DEFAULT);
        SPEC = BUILDER.build();
    }
}