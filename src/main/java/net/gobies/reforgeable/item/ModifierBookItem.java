package net.gobies.reforgeable.item;

import net.gobies.reforgeable.helper.QualityType;
import net.gobies.reforgeable.init.RFDataComponents;
import net.gobies.reforgeable.init.RFItems;
import net.gobies.reforgeable.util.Quality;
import net.gobies.reforgeable.util.QualityUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class ModifierBookItem extends Item {
    public ModifierBookItem(Properties properties) {
        super(properties.stacksTo(1).rarity(Rarity.UNCOMMON));
    }

    public static ItemStack create(QualityType type, Quality quality) {
        ItemStack stack = new ItemStack(RFItems.ModifierBook.get());
        stack.set(RFDataComponents.QUALITY_TYPE, type.key);
        QualityUtil.setQuality(stack, quality);
        return stack;
    }

    public static String getTypeKey(ItemStack stack) {
        return stack.get(RFDataComponents.QUALITY_TYPE.get());
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull TooltipContext context, @NotNull List<Component> tooltip, @NotNull TooltipFlag tooltipFlag) {
        String typeKey = getTypeKey(stack);
        if (typeKey != null) {
            String qualityType = typeKey.substring(0, 1).toUpperCase() + typeKey.substring(1).toLowerCase();
            tooltip.add(Component.literal("Type: ").withStyle(ChatFormatting.GRAY).append(Component.literal(qualityType).withStyle(ChatFormatting.BLUE)));
        }
    }
}