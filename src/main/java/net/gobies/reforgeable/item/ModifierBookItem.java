package net.gobies.reforgeable.item;

import net.gobies.reforgeable.helper.QualityType;
import net.gobies.reforgeable.init.RFItems;
import net.gobies.reforgeable.util.QualityUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ModifierBookItem extends Item {
    public ModifierBookItem(Properties properties) {
        super(properties.stacksTo(1).rarity(Rarity.UNCOMMON));
    }

    private static final String QUALITY_TYPE_KEY = "QualityType";

    public static ItemStack create(QualityType type, String qualityName) {
        ItemStack stack = new ItemStack(RFItems.ModifierBook.get());
        stack.getOrCreateTag().putString(QUALITY_TYPE_KEY, type.key);
        QualityUtil.setQuality(stack, qualityName);
        return stack;
    }

    public static String getTypeKey(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains(QUALITY_TYPE_KEY)) {
            return null;
        }
        return tag.getString(QUALITY_TYPE_KEY);
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @Nullable Level level, @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        String typeKey = getTypeKey(stack);
        if (typeKey != null) {
            String qualityType = typeKey.substring(0, 1).toUpperCase() + typeKey.substring(1).toLowerCase();
            tooltip.add(Component.literal("Type: ").withStyle(ChatFormatting.GRAY).append(Component.literal(qualityType).withStyle(ChatFormatting.BLUE)));
        }
    }
}