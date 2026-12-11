package net.gobies.reforgeable.events;

import net.gobies.reforgeable.compat.curios.CuriosCompat;
import net.gobies.reforgeable.compat.moreartifacts.MoreArtifactsCompat;
import net.gobies.reforgeable.config.CommonConfig;
import net.gobies.reforgeable.config.QualityConfig;
import net.gobies.reforgeable.helper.QualityHelper;
import net.gobies.reforgeable.init.RFItems;
import net.gobies.reforgeable.item.ModifierBookItem;
import net.gobies.reforgeable.util.Modifier;
import net.gobies.reforgeable.util.Quality;
import net.gobies.reforgeable.util.QualityUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AnvilUpdateEvent;
import net.minecraftforge.event.ItemAttributeModifierEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.*;

public class QualityEvents {

    public static void register() {
        MinecraftForge.EVENT_BUS.register(new QualityEvents());
    }

    private static final EquipmentSlot[] SAVE_SLOTS = EquipmentSlot.values();

    @SubscribeEvent
    public void onLivingTick(LivingEvent.LivingTickEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide()) return;

        int updateRate = Math.max(1, CommonConfig.QUALITY_UPDATE_RATE.get());
        if (entity.tickCount % updateRate != 0) return;

        if (entity instanceof Player player) {
            QualityHelper.luckHolder.set(player.getLuck());
            try {
                List<ItemStack> inventory = player.getInventory().items;
                for (ItemStack stack : inventory) {
                    QualityUtil.processItemQuality(stack);
                }
            } finally {
                QualityHelper.luckHolder.remove();
            }
        } else {
            for (EquipmentSlot saveSlot : SAVE_SLOTS) {
                QualityUtil.processItemQuality(entity.getItemBySlot(saveSlot));
            }
        }
    }

    @SubscribeEvent
    public void onItemAttributeModifier(ItemAttributeModifierEvent event) {
        ItemStack stack = event.getItemStack();
        String qualityName = QualityUtil.getQuality(stack);

        if (qualityName.isEmpty() || !QualityUtil.isValidQualityItem(stack)) return;

        boolean maShield = MoreArtifactsCompat.isMAShield(stack);

        if (CuriosCompat.isCurio(stack) && !MoreArtifactsCompat.isMAShield(stack)) return;

        EquipmentSlot slot;

        if (maShield) {
            slot = EquipmentSlot.OFFHAND;
        } else if (QualityUtil.isShield(stack)) {
            slot = EquipmentSlot.OFFHAND;
        } else if (QualityUtil.isPetArmor(stack)) {
            slot = EquipmentSlot.CHEST;
        } else if (stack.getItem() instanceof ArmorItem armor) {
            slot = armor.getEquipmentSlot();
        } else {
            slot = EquipmentSlot.MAINHAND;
        }

        if (event.getSlotType() != slot) return;

        Quality quality = QualityUtil.getQualityForStack(stack, qualityName);
        String slotName = slot.getName();

        for (Modifier modifier : quality.modifiers()) {
            UUID baseAttributeUuid = modifier.getUuid();
            String uniqueSeed = quality.name() + baseAttributeUuid + slotName;
            UUID uuidFromBytes = UUID.nameUUIDFromBytes(uniqueSeed.getBytes());

            AttributeModifier attributeModifier = new AttributeModifier(
                    uuidFromBytes,
                    "Reforgeable " + qualityName,
                    modifier.value(),
                    QualityConfig.ATTRIBUTE_OPERATION.getOrDefault(modifier.attribute(), AttributeModifier.Operation.MULTIPLY_BASE)
            );
            event.addModifier(modifier.attribute(), attributeModifier);
        }
    }

    @SubscribeEvent
    public void onAnvilUpdate(AnvilUpdateEvent event) {
        ItemStack leftSlot = event.getLeft();
        ItemStack rightSlot = event.getRight();

        if (!rightSlot.is(RFItems.ModifierBook.get()) || !QualityUtil.isValidQualityItem(leftSlot) || QualityUtil.isBlacklisted(leftSlot)) {
            return;
        }

        String type = ModifierBookItem.getTypeKey(rightSlot);
        String qualityName = QualityUtil.getQuality(rightSlot);
        if (type == null || qualityName.isEmpty()) return;

        List<Quality> selectedQualities = QualityConfig.QUALITY_HOLDER.getOrDefault(type, Collections.emptyList());
        Quality quality = QualityHelper.resolve(selectedQualities, qualityName);
        if (quality == null || !QualityUtil.getQualities(leftSlot).contains(quality)) return;

        int cost;
        if (quality.weight() <= 0) {
            cost = 30;
        } else {
            cost = Math.max(5, 18 - quality.weight());
        }

        ItemStack output = leftSlot.copy();
        QualityUtil.setQuality(output, qualityName);

        String itemName = event.getName();
        if (itemName != null && !itemName.isBlank() && !itemName.equals(leftSlot.getHoverName().getString())) {
            output.setHoverName(Component.literal(itemName));
            cost += 1;
        }

        event.setOutput(output);
        event.setCost(cost);
        event.setMaterialCost(1);
    }

    @SubscribeEvent
    public void onServerStarting(ServerAboutToStartEvent event) {
        QualityConfig.loadJsonConfig();
        QualityHelper.initializeConfig();
    }
}