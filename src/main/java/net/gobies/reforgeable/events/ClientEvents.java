package net.gobies.reforgeable.events;

import net.gobies.reforgeable.Reforgeable;
import net.gobies.reforgeable.client.TooltipStyle;
import net.gobies.reforgeable.compat.curios.CuriosCompat;
import net.gobies.reforgeable.config.ClientConfig;
import net.gobies.reforgeable.init.RFItems;
import net.gobies.reforgeable.util.Quality;
import net.gobies.reforgeable.util.QualityUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import java.util.List;

@EventBusSubscriber(modid = Reforgeable.MOD_ID, value = Dist.CLIENT)
public class ClientEvents {

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        String qualityName = QualityUtil.getQuality(stack);
        boolean isModifierBook = stack.is(RFItems.ModifierBook.get());

        if (qualityName.isEmpty() || qualityName.equalsIgnoreCase("none") || (!isModifierBook && !QualityUtil.isValidQualityItem(stack))) {
            return;
        }

        Quality quality = QualityUtil.getQualityForStack(stack, qualityName);
        if (quality == null || quality.modifiers() == null || quality.modifiers().length == 0) {
            return;
        }

        List<Component> qualityLines = QualityUtil.getQualityTooltips(quality, stack);
        if (!qualityLines.isEmpty()) {
            List<Component> tooltip = event.getToolTip();
            TooltipStyle style = ClientConfig.TOOLTIP_STYLE.get();

            if (style == TooltipStyle.DEFAULT) {
                qualityLines.addFirst(Component.empty());
            } else {
                qualityLines.removeFirst();
                if (style == TooltipStyle.MERGED) {
                    mergeModifiers(tooltip, qualityLines);
                }
                if (!qualityLines.isEmpty() && CuriosCompat.isLoaded()) {
                    CuriosCompat.addModifierTooltip(stack, tooltip, qualityLines);
                }
            }

            tooltip.addAll(qualityLines);
        }
    }

    public static void mergeModifiers(List<Component> tooltip, List<Component> qualityLines) {
        qualityLines.removeIf(component -> {
            String[] parts = component.getString().split(" ", 2);
            if (parts.length < 2) return false;

            String bonus = parts[0];
            String attribute = parts[1];

            for (int i = 1; i < tooltip.size(); i++) {
                Component line = tooltip.get(i);
                String text = line.getString();

                if (text.endsWith(" " + attribute)) {
                    int pos = text.lastIndexOf(" " + attribute);
                    String merged = text.substring(0, pos) + " (" + bonus + ")" + text.substring(pos);
                    tooltip.set(i, Component.literal(merged).withStyle(line.getStyle()));
                    return true;
                }
            }
            return false;
        });
    }
}