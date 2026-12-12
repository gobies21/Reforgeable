package net.gobies.reforgeable.mixin;


import net.gobies.reforgeable.helper.QualityHelper;
import net.gobies.reforgeable.init.RFItems;
import net.gobies.reforgeable.init.RFVillagers;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerData;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Villager.class)
public abstract class VillagerMixin extends AbstractVillager {
    public VillagerMixin(EntityType<? extends AbstractVillager> type, Level level) {
        super(type, level);
    }

    @Shadow
    public abstract VillagerData getVillagerData();

    @Inject(
            method = "needsToRestock",
            at = @At("HEAD"),
            cancellable = true
    )
    private void restockBooks(CallbackInfoReturnable<Boolean> cir) {
        if (this.getVillagerData().getProfession() != RFVillagers.REFORGER.get()) return;

        for (MerchantOffer offer : this.getOffers()) {
            if (offer.getResult().is(RFItems.ModifierBook.get()) && offer.needsRestock()) {
                cir.setReturnValue(true);
                return;
            }
        }
        cir.setReturnValue(false);
    }

    @Inject(
            method = "restock",
            at = @At("HEAD")
    )
    private void setLuck(CallbackInfo ci) {
        if (this.getVillagerData().getProfession() != RFVillagers.REFORGER.get()) return;

        if (this.getPersistentData().contains("ReforgerLuck")) {
            QualityHelper.luckHolder.set(this.getPersistentData().getFloat("ReforgerLuck"));
        } else {
            Player player = this.level().getNearestPlayer(this, 8.0);
            if (player != null) {
                QualityHelper.luckHolder.set(player.getLuck());
            }
        }
    }

    @Inject(
            method = "restock",
            at = @At("RETURN")
    )
    private void clearLuck(CallbackInfo ci) {
        QualityHelper.luckHolder.remove();
        this.getPersistentData().remove("ReforgerLuck");
    }
}