package net.gobies.reforgeable.mixin;

import net.gobies.reforgeable.client.TooltipStyle;
import net.gobies.reforgeable.config.ClientConfig;
import net.gobies.reforgeable.init.RFItems;
import net.gobies.reforgeable.util.Quality;
import net.gobies.reforgeable.util.QualityUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.loading.FMLLoader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ItemStack.class, priority = 1500)
public abstract class ItemStackMixin {

    @Inject(
            method = "getHoverName",
            at = @At("RETURN"),
            cancellable = true
    )
    private void adjustDisplayName(CallbackInfoReturnable<Component> cir) {
        if (!FMLLoader.getDist().isClient() || ClientConfig.TOOLTIP_STYLE.get() == TooltipStyle.DEFAULT) {
            return;
        }

        ItemStack stack = (ItemStack) (Object) this;
        String qualityName = QualityUtil.getQuality(stack);

        boolean isModifierBook = stack.is(RFItems.ModifierBook.get());
        if (qualityName.isEmpty() || qualityName.equalsIgnoreCase("none") || (!isModifierBook && !QualityUtil.isValidQualityItem(stack))) {
            return;
        }

        Quality quality = QualityUtil.getQualityForStack(stack, qualityName);
        if (quality == null || quality.modifiers() == null || quality.modifiers().length == 0) {
            return;
        }

        cir.setReturnValue(Component.translatable("item.quality." + quality.name().toLowerCase()).append(" ").append(cir.getReturnValue().getString()).withStyle(style -> style.withColor(quality.color())));
    }
}