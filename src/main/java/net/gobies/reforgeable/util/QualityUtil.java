package net.gobies.reforgeable.util;

import net.gobies.reforgeable.client.TooltipStyle;
import net.gobies.reforgeable.compat.QualityCompat;
import net.gobies.reforgeable.compat.artifice.ArtificeCompat;
import net.gobies.reforgeable.compat.curios.CuriosCompat;
import net.gobies.reforgeable.compat.moreartifacts.MoreArtifactsCompat;
import net.gobies.reforgeable.compat.overgeared.OvergearedCompat;
import net.gobies.reforgeable.compat.spellbooks.SpellbooksCompat;
import net.gobies.reforgeable.config.ClientConfig;
import net.gobies.reforgeable.config.CommonConfig;
import net.gobies.reforgeable.config.QualityConfig;
import net.gobies.reforgeable.helper.QualityHelper;
import net.gobies.reforgeable.helper.QualityType;
import net.gobies.reforgeable.init.RFDataComponents;
import net.gobies.reforgeable.init.RFItems;
import net.gobies.reforgeable.item.ModifierBookItem;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.*;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class QualityUtil {

    private static final Map<Item, Boolean> ITEM_LIST = new ConcurrentHashMap<>();

    public static boolean isValidQualityItem(ItemStack stack) {
        if (stack.isEmpty()) return false;
        return ITEM_LIST.computeIfAbsent(stack.getItem(), item -> !getQualities(stack).isEmpty());
    }

    public static boolean isHelmet(ItemStack stack) {
        if (stack.getItem() instanceof ArmorItem armor) {
            return armor.getEquipmentSlot().equals(EquipmentSlot.HEAD);
        }
        return false;
    }

    public static boolean isChestplate(ItemStack stack) {
        if (stack.getItem() instanceof ArmorItem armor) {
            return armor.getEquipmentSlot().equals(EquipmentSlot.CHEST);
        }
        return false;
    }

    public static boolean isLeggings(ItemStack stack) {
        if (stack.getItem() instanceof ArmorItem armor) {
            return armor.getEquipmentSlot().equals(EquipmentSlot.LEGS);
        }
        return false;
    }

    public static boolean isFeet(ItemStack stack) {
        if (stack.getItem() instanceof ArmorItem armor) {
            return armor.getEquipmentSlot().equals(EquipmentSlot.FEET);
        }
        return false;
    }

    public static boolean isShield(ItemStack stack) {
        if (stack.getItem() instanceof ShieldItem) {
            return true;
        }
        return getConfigItems(stack, QualityType.SHIELD);
    }

    public static boolean isPetArmor(ItemStack stack) {
        if (stack.getItem() instanceof AnimalArmorItem) {
            return true;
        }
        if (QualityCompat.isPetArmor(stack)) return true;
        return getConfigItems(stack, QualityType.PET);
    }

    public static boolean isWeapon(ItemStack stack) {
        Item item = stack.getItem();
        if ((item instanceof TieredItem && !(item instanceof DiggerItem)) || item instanceof TridentItem) {
            return true;
        }
        return getConfigItems(stack, QualityType.WEAPON);
    }

    public static boolean isTool(ItemStack stack) {
        if (stack.getItem() instanceof DiggerItem) {
            return true;
        }
        return getConfigItems(stack, QualityType.TOOL);
    }

    public static boolean isBow(ItemStack stack) {
        if (stack.getItem() instanceof ProjectileWeaponItem) {
            return true;
        }
        if (QualityCompat.isBow(stack)) return true;
        return getConfigItems(stack,  QualityType.BOW);
    }

    public static boolean isFishingRod(ItemStack stack) {
        if (stack.getItem() instanceof FishingRodItem) {
            return true;
        }
        return getConfigItems(stack, QualityType.ROD);
    }

    public static boolean isBlacklisted(ItemStack stack) {
        return getConfigItems(stack, QualityType.BLACKLIST);
    }

    public static String getQuality(ItemStack stack) {
        if (hasQuality(stack)) {
            Quality quality = stack.get(RFDataComponents.QUALITY.get());
            return quality != null ? quality.name() : "";
        }
        return "";
    }

    public static boolean hasQuality(ItemStack stack) {
        return !stack.isEmpty() && stack.has(RFDataComponents.QUALITY.get());
    }

    public static void setQuality(ItemStack stack, Quality quality) {
        if (stack.isEmpty()) return;

        if (quality == null) {
            stack.remove(RFDataComponents.QUALITY.get());
        } else {
            stack.set(RFDataComponents.QUALITY.get(), quality);
        }
    }

    public static void removeQuality(ItemStack stack) {
        if (stack.isEmpty()) return;

        if (stack.getComponents().equals(RFDataComponents.QUALITY)) {
            stack.remove(RFDataComponents.QUALITY.get());
        }
    }

    public static Quality getQualityForStack(ItemStack stack, String... qualityName) {
        if (stack.is(RFItems.ModifierBook.get())) {
            String typeKey = ModifierBookItem.getTypeKey(stack);
            List<Quality> list = QualityConfig.QUALITY_HOLDER.getOrDefault(typeKey, Collections.emptyList());
            return QualityHelper.resolve(list, qualityName);
        }
        List<Quality> list = getQualities(stack);
        return QualityHelper.resolve(list, qualityName);
    }

    public static List<Quality> getQualities(ItemStack stack) {
        QualityType type = QualityType.NONE;

        if (MoreArtifactsCompat.isMAShield(stack)) type = QualityType.CURIO;
        else if (isWeapon(stack)) type = QualityType.WEAPON;
        else if (isTool(stack)) type = QualityType.TOOL;
        else if (isBow(stack)) type = QualityType.BOW;
        else if (isShield(stack)) type = QualityType.SHIELD;
        else if (isFishingRod(stack)) type = QualityType.ROD;
        else if (isHelmet(stack)) type = QualityType.HELMET;
        else if (isChestplate(stack)) type = QualityType.CHESTPLATE;
        else if (isLeggings(stack)) type = QualityType.LEGGINGS;
        else if (isFeet(stack)) type = QualityType.BOOTS;
        else if (isPetArmor(stack)) type = QualityType.PET;
        else if (SpellbooksCompat.isMagicItem(stack)) type = QualityType.MAGIC;
        else if (ArtificeCompat.isGunItem(stack)) type = QualityType.GUN;
        else if (CuriosCompat.isLoaded() && CuriosCompat.isCurio(stack)) type = QualityType.CURIO;

        List<Quality> qualities = QualityConfig.QUALITY_HOLDER.getOrDefault(type.key, Collections.emptyList());
        if (OvergearedCompat.isLoaded() && !OvergearedCompat.isPerfectOrMaster(stack)) {
            String flawlessQuality = "flawless";
            return qualities.stream().filter(q -> !flawlessQuality.equalsIgnoreCase(q.name())).toList();
        }
        return qualities;
    }

    public static List<Component> getQualityTooltips(Quality quality, ItemStack gearStack) {
        List<Component> lines = new ArrayList<>();
        if (quality == null) return lines;
        String qualityKey = "item.quality." + quality.name().toLowerCase();
        ChatFormatting labelColor = CuriosCompat.isLoaded() && CuriosCompat.isCurio(gearStack) ? ChatFormatting.GOLD : ChatFormatting.GRAY;
        lines.add(Component.translatable("reforgeable.quality").withStyle(labelColor).append(Component.translatable(qualityKey).withStyle(style -> style.withColor(quality.color()))));
        if (quality.modifiers() != null) {
            for (Modifier modifier : quality.modifiers()) {
                double value = modifier.value();

                String prefix = "";
                /*
                if (FirstAidCompat.isLoaded() && FirstAidCompat.isTooltipReplaced(modifier.attribute(), gearStack)) {
                    prefix = Component.translatable("reforgeable.locational").getString();
                    value = FirstAidCompat.scaleValue(modifier.attribute(), gearStack, value);
                }

                 */

                AttributeModifier.Operation operation = QualityConfig.ATTRIBUTE_OPERATION.getOrDefault(modifier.attribute(), AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
                boolean isPercentage = operation == AttributeModifier.Operation.ADD_MULTIPLIED_BASE;
                if (isPercentage) {
                    value *= 100.0;
                }
                String displayNumber = BigDecimal.valueOf(value).stripTrailingZeros().toPlainString();
                String sign = value > 0 ? "+" : "";
                String suffix = isPercentage ? "% " : " ";
                String attributeName = Component.translatable(modifier.attribute().getDescriptionId()).getString();
                ChatFormatting positiveColor = ClientConfig.TOOLTIP_STYLE.get() == TooltipStyle.TERRARIA ? ChatFormatting.GREEN : ChatFormatting.BLUE;
                ChatFormatting negativeColor = ChatFormatting.RED;
                ChatFormatting statColor = value > 0 ? positiveColor : negativeColor;
                lines.add(Component.literal(sign + displayNumber + suffix + prefix + attributeName).withStyle(statColor));
            }
        }
        return lines;
    }

    public static void processItemQuality(ItemStack stack) {
        if (stack.isEmpty() || !QualityUtil.isValidQualityItem(stack)) return;
        if (QualityUtil.hasQuality(stack)) {
            if (QualityUtil.isBlacklisted(stack)) QualityUtil.removeQuality(stack);
            return;
        }

        if (QualityUtil.isBlacklisted(stack)) return;

        double luckBonus = 0.0;
        Float luck = QualityHelper.luckHolder.get();
        if (luck != null && luck > 0) {
            luckBonus = Math.min(luck * CommonConfig.LUCK_SCALE.get(), Math.max(0.0, CommonConfig.NO_QUALITY_CHANCE.get() - 0.25));
        }

        if (Math.random() < CommonConfig.NO_QUALITY_CHANCE.get() - luckBonus) {
            QualityUtil.setQuality(stack, Quality.NONE_QUALITY);
        } else {
            Quality rolled = QualityUtil.getQualityForStack(stack);
            if (rolled != null) {
                QualityUtil.setQuality(stack, rolled);
            }
        }
    }

    public static boolean getConfigItems(ItemStack stack, QualityType type) {
        if (stack.isEmpty()) return false;
        if (!QualityHelper.isInitialized) QualityHelper.initializeConfig();

        if (type.items.contains(stack.getItem())) {
            return true;
        }

        if (type.tags.isEmpty()) return false;

        for (TagKey<Item> tagKey : type.tags) {
            if (stack.is(tagKey)) {
                return true;
            }
        }
        return false;
    }
}