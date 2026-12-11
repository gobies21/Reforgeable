package net.gobies.reforgeable.compat.curios;

import net.gobies.reforgeable.compat.QualityCompat;
import net.gobies.reforgeable.config.CommonConfig;
import net.gobies.reforgeable.helper.QualityType;
import net.gobies.reforgeable.util.QualityUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.ModList;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.CuriosCapability;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

public class CuriosCompat {

    private static Boolean isCuriosLoaded = null;
    private static final Map<Item, Boolean> CURIO_LIST = new WeakHashMap<>();

    public static boolean isLoaded() {
        if (isCuriosLoaded == null) {
            isCuriosLoaded = ModList.get().isLoaded("curios");
        }
        return isCuriosLoaded;
    }

    public static boolean isCurio(ItemStack stack) {
        if (stack.isEmpty() || !isLoaded()) return false;
        if (!CommonConfig.CURIO_QUALITIES.get()) return false;
        if (QualityCompat.isCurio(stack)) return true;
        if (QualityUtil.getConfigItems(stack, QualityType.CURIO)) return true;
        return CURIO_LIST.computeIfAbsent(stack.getItem(), item -> stack.getCapability(CuriosCapability.ITEM).isPresent());
    }

    public static void addModifierTooltip(ItemStack stack, List<Component> tooltip, List<Component> qualityLines) {
        Set<String> slots = CuriosApi.getItemStackSlots(stack, true).keySet();
        if (slots.isEmpty()) return;

        String slot = slots.iterator().next();
        Component header = Component.translatable("curios.modifiers." + slot).withStyle(ChatFormatting.GOLD);

        for (Component line : tooltip) {
            if (line.getString().equals(header.getString())) {
                return;
            }
        }

        qualityLines.add(0, Component.empty());
        qualityLines.add(1, header);
    }
}