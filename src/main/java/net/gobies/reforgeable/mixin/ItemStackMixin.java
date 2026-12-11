package net.gobies.reforgeable.mixin;

import com.google.common.collect.LinkedHashMultimap;
import com.google.common.collect.Multimap;
import net.gobies.reforgeable.client.TooltipStyle;
import net.gobies.reforgeable.config.ClientConfig;
import net.gobies.reforgeable.init.RFItems;
import net.gobies.reforgeable.util.Quality;
import net.gobies.reforgeable.util.QualityUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.LinkedHashMap;
import java.util.Map;

@Mixin(value = ItemStack.class, priority = 1500)
public abstract class ItemStackMixin {

    @ModifyVariable(
            method = "getTooltipLines",
            at = @At(
                    value = "INVOKE_ASSIGN",
                    target = "Lnet/minecraft/world/item/ItemStack;getAttributeModifiers(Lnet/minecraft/world/entity/EquipmentSlot;)Lcom/google/common/collect/Multimap;"
            ),
            ordinal = 0
    )
    private Multimap<Attribute, AttributeModifier> filterAttributes(Multimap<Attribute, AttributeModifier> original) {
        if (original == null || original.isEmpty()) {
            return original;
        }

        Multimap<Attribute, AttributeModifier> filtered = LinkedHashMultimap.create();
        Map<Attribute, AttributeModifier> modifiedAttributes = new LinkedHashMap<>();
        for (Map.Entry<Attribute, AttributeModifier> entry : original.entries()) {
            AttributeModifier modifier = entry.getValue();

            if (modifier != null) {
                if (modifier.getName().startsWith("Reforgeable ")) {
                    continue;
                }
                if (modifier.getName().equals("Overgeared")) {
                    modifiedAttributes.merge(entry.getKey(), modifier, (a, b) -> Math.abs(a.getAmount()) >= Math.abs(b.getAmount()) ? a : b);
                } else {
                    filtered.put(entry.getKey(), modifier);
                }
            }
        }

        modifiedAttributes.forEach(filtered::put);
        return filtered;
    }

    @Inject(
            method = "getHoverName",
            at = @At("RETURN"),
            cancellable = true
    )
    private void adjustDisplayName(CallbackInfoReturnable<Component> cir) {
        if (!FMLEnvironment.dist.isClient() || ClientConfig.TOOLTIP_STYLE.get() == TooltipStyle.DEFAULT) {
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