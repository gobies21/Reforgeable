package net.gobies.reforgeable.mixin;

import net.gobies.reforgeable.config.CommonConfig;
import net.gobies.reforgeable.helper.QualityType;
import net.gobies.reforgeable.init.RFItems;
import net.gobies.reforgeable.item.ModifierBookItem;
import net.gobies.reforgeable.util.ModifierBookResult;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = MerchantOffer.class, priority = 1500)
public abstract class MerchantOfferMixin {
    @Shadow @Final @Mutable private ItemCost baseCostA;
    @Shadow @Final @Mutable private ItemStack result;
    @Shadow @Final @Mutable private int maxUses;
    @Shadow private int uses;
    @Shadow @Final private int xp;

    @Inject(
            method = "resetUses",
            at = @At("HEAD")
    )
    private void rerollModifierBook(CallbackInfo ci) {
        if (!CommonConfig.ENABLE_MODIFIER_RESTOCK.get() || !this.result.is(RFItems.ModifierBook.get())) return;
        if (this.uses == 0) return;

        String typeKey = ModifierBookItem.getTypeKey(this.result);
        if (typeKey == null) return;

        QualityType rolledType = null;
        for (QualityType type : QualityType.values()) {
            if (type.key.equals(typeKey)) {
                rolledType = type;
                break;
            }
        }
        if (rolledType == null) return;

        ModifierBookResult rolled = ModifierBookResult.rollBookTrade(rolledType, this.xp >= 45, this.xp >= 50, 14, 24, RandomSource.create());
        if (rolled == null) return;

        this.result = rolled.book();
        this.maxUses = rolled.maxUses();

        if (rolled.emeralds() > 24 || this.baseCostA.count() > 24) {
            this.baseCostA = new ItemCost(Items.EMERALD, rolled.emeralds());
        }
    }
}