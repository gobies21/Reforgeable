package net.gobies.reforgeable.mixin;

import com.google.common.collect.LinkedHashMultimap;
import com.google.common.collect.Multimap;
import net.gobies.reforgeable.init.RFDataComponents;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.util.AttributeUtil;
import net.neoforged.neoforge.common.util.AttributeTooltipContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

@Mixin(value = AttributeUtil.class, remap = false)
public class AttributeUtilMixin {

    @Inject(
            method = "applyTextFor",
            at = @At("HEAD")
    )
    private static void filterAttributes(ItemStack stack, Consumer<Component> tooltip, Multimap<Holder<Attribute>, AttributeModifier> modifierMap, AttributeTooltipContext ctx, CallbackInfo ci) {
        if (modifierMap == null || modifierMap.isEmpty()) return;

        if (stack.has(RFDataComponents.QUALITY.get())) {
            Map<Holder<Attribute>, AttributeModifier> overgeared = new HashMap<>();
            for (var entry : modifierMap.entries()) {
                AttributeModifier modifier = entry.getValue();
                if (modifier != null && modifier.id().getNamespace().equals("overgeared")) {
                    overgeared.merge(entry.getKey(), modifier, (a, b) -> Math.abs(a.amount()) >= Math.abs(b.amount()) ? a : b);
                }
            }

            modifierMap.entries().removeIf(entry -> {
                AttributeModifier modifier = entry.getValue();
                if (modifier == null) return false;
                if (modifier.id().getNamespace().equals("reforgeable")) return true;
                return modifier.id().getNamespace().equals("overgeared") && overgeared.get(entry.getKey()) != modifier;
            });
        }

        Multimap<Holder<Attribute>, AttributeModifier> original = LinkedHashMultimap.create(modifierMap);
        modifierMap.clear();

        if (!(stack.getItem() instanceof ArmorItem)) {
            for (var entry : original.entries()) {
                if (Attributes.ATTACK_DAMAGE.equals(entry.getKey())) modifierMap.put(entry.getKey(), entry.getValue());
            }
            for (var entry : original.entries()) {
                if (Attributes.ATTACK_SPEED.equals(entry.getKey())) modifierMap.put(entry.getKey(), entry.getValue());
            }
            for (var entry : original.entries()) {
                if (Attributes.ENTITY_INTERACTION_RANGE.equals(entry.getKey())) modifierMap.put(entry.getKey(), entry.getValue());
            }
            for (var entry : original.entries()) {
                if (!Attributes.ATTACK_DAMAGE.equals(entry.getKey()) && !Attributes.ATTACK_SPEED.equals(entry.getKey()) && !Attributes.ENTITY_INTERACTION_RANGE.equals(entry.getKey())) {
                    modifierMap.put(entry.getKey(), entry.getValue());
                }
            }
        } else {
            for (var entry : original.entries()) {
                if (Attributes.ARMOR.equals(entry.getKey())) modifierMap.put(entry.getKey(), entry.getValue());
            }
            for (var entry : original.entries()) {
                if (Attributes.ARMOR_TOUGHNESS.equals(entry.getKey())) modifierMap.put(entry.getKey(), entry.getValue());
            }
            for (var entry : original.entries()) {
                if (Attributes.KNOCKBACK_RESISTANCE.equals(entry.getKey())) modifierMap.put(entry.getKey(), entry.getValue());
            }
            for (var entry : original.entries()) {
                if (!Attributes.ARMOR.equals(entry.getKey()) && !Attributes.ARMOR_TOUGHNESS.equals(entry.getKey()) && !Attributes.KNOCKBACK_RESISTANCE.equals(entry.getKey())) {
                    modifierMap.put(entry.getKey(), entry.getValue());
                }
            }
        }
    }
}