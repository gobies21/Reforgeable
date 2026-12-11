package net.gobies.reforgeable.util;

import net.gobies.reforgeable.config.CommonConfig;
import net.gobies.reforgeable.config.QualityConfig;
import net.gobies.reforgeable.helper.QualityHelper;
import net.gobies.reforgeable.helper.QualityType;
import net.gobies.reforgeable.item.ModifierBookItem;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.TextColor;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public record ModifierBookResult(ItemStack book, int emeralds, int maxUses, boolean isTreasure) {

    @Nullable
    public static ModifierBookResult rollBookTrade(QualityType rolledType, boolean allowRare, boolean allowTreasure, int minEmeralds, int maxEmeralds, RandomSource random) {
        int maxWeight = CommonConfig.MAX_WEIGHT.get();
        boolean allowTreasureTrades = CommonConfig.ALLOW_TREASURE_TRADES.get();
        boolean allowNegativeTrades = CommonConfig.ALLOW_SPECIAL_TRADES.get();
        Set<TextColor> badColors = Stream.of(ChatFormatting.RED, ChatFormatting.DARK_RED, ChatFormatting.GRAY, ChatFormatting.DARK_GRAY).map(TextColor::fromLegacyFormat).filter(Objects::nonNull).collect(Collectors.toSet());

        List<Quality> normalPool = new ArrayList<>();
        List<Quality> treasurePool = new ArrayList<>();

        for (Quality quality : QualityConfig.QUALITY_HOLDER.getOrDefault(rolledType.key, List.of())) {
            if (badColors.contains(quality.color())) continue;

            if (quality.weight() == 0) {
                if (allowTreasureTrades) treasurePool.add(quality);
            } else if (quality.weight() < 0) {
                if (allowNegativeTrades) treasurePool.add(quality);
            } else if (allowRare || quality.weight() > maxWeight) {
                normalPool.add(quality);
            }
        }

        Float luck = QualityHelper.luckHolder.get();
        double treasureChance = CommonConfig.TREASURE_CHANCE.get() + (luck != null ? luck : 0.0F) * CommonConfig.TREASURE_LUCK_FACTOR.get();
        boolean isTreasure = allowTreasure && !treasurePool.isEmpty() && random.nextDouble() < treasureChance;

        Quality rolled = isTreasure ? treasurePool.get(random.nextInt(treasurePool.size())) : QualityHelper.resolve(normalPool);

        if (rolled == null) return null;

        boolean isRare = isTreasure || rolled.weight() <= maxWeight;
        int emeralds = isTreasure ? 64 : (isRare ? Mth.nextInt(random, 44, 64) : Mth.nextInt(random, minEmeralds, maxEmeralds));
        int maxUses = isRare ? 1 : 2;

        return new ModifierBookResult(ModifierBookItem.create(rolledType, rolled.name()), emeralds, maxUses, isTreasure && rolled.weight() == 0);
    }
}