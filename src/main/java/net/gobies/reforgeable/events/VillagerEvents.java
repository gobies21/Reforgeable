package net.gobies.reforgeable.events;

import com.mojang.datafixers.util.Pair;
import net.gobies.reforgeable.Reforgeable;
import net.gobies.reforgeable.config.CommonConfig;
import net.gobies.reforgeable.config.QualityConfig;
import net.gobies.reforgeable.helper.QualityHelper;
import net.gobies.reforgeable.helper.QualityType;
import net.gobies.reforgeable.init.RFBlocks;
import net.gobies.reforgeable.init.RFVillagers;
import net.gobies.reforgeable.mixin.StructureTemplatePoolAccessor;
import net.gobies.reforgeable.util.ModifierBookResult;
import net.gobies.reforgeable.util.Quality;
import net.gobies.reforgeable.util.QualityUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.levelgen.structure.pools.SinglePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.BasicItemListing;
import net.neoforged.neoforge.event.entity.player.TradeWithVillagerEvent;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@EventBusSubscriber
public class VillagerEvents {

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onVillagerTrades(VillagerTradesEvent event) {
        if (event.getType() == RFVillagers.REFORGER.get()) {
            var trades = event.getTrades();

            trades.get(1).add(new BasicItemListing(new ItemStack(Items.IRON_INGOT, 4), new ItemStack(Items.EMERALD, 1), 8, 2, 0.05F));
            trades.get(1).add(new BasicItemListing(new ItemStack(Items.EMERALD, 1), new ItemStack(Items.COPPER_INGOT, 6), 8, 2, 0.05F));
            trades.get(1).add(new ReforgerTrades(false, false, 5, 10, 5));

            trades.get(2).add(new BasicItemListing(new ItemStack(Items.COPPER_INGOT, 12), new ItemStack(Items.EMERALD, 1), 12, 5, 0.05F));
            trades.get(2).add(new BasicItemListing(new ItemStack(Items.EMERALD, 2), new ItemStack(Items.IRON_INGOT, 3), 8, 5, 0.05F));
            trades.get(2).add(new BasicItemListing(new ItemStack(Items.EMERALD, 6), new ItemStack(Items.GRINDSTONE, 1), 2, 10, 0.10F));
            trades.get(2).add(new ReforgerTrades(false, false, 8, 12, 30));

            trades.get(3).add(new BasicItemListing(new ItemStack(Items.EMERALD, 2), new ItemStack(Items.GOLD_INGOT, 3), 6, 10, 0.05F));
            trades.get(3).add(new BasicItemListing(new ItemStack(Items.EMERALD, 4), new ItemStack(Items.EXPERIENCE_BOTTLE, 3), 6, 10, 0.05F));
            trades.get(3).add(new ReforgerTrades(false, false, 10, 16, 40));

            trades.get(4).add(new BasicItemListing(new ItemStack(Items.DIAMOND, 1), new ItemStack(Items.EMERALD, 2), 8, 15, 0.05F));
            trades.get(4).add(new BasicItemListing(new ItemStack(Items.EMERALD, 18), new ItemStack(Items.ANVIL, 1), 1, 15, 0.10F));
            trades.get(4).add(new ReforgerTrades(true, false, 14, 20, 45));

            trades.get(5).add(new BasicItemListing(new ItemStack(Items.EMERALD, 24), new ItemStack(Items.DIAMOND, 3), 2, 30, 0.25F));
            trades.get(5).add(new ReforgerTrades(true, true, 18, 24, 50));
            trades.get(5).add((trader, rand) -> new MerchantOffer(new ItemCost(Items.EMERALD, Mth.nextInt(rand, 25, 45)), new ItemStack(RFBlocks.ReforgingStationItem.get()), 1, 50, 0.05F));
        }

        for (int level = 1; level <= 5; level++) {
            List<VillagerTrades.ItemListing> trades = event.getTrades().get(level);
            if (trades != null) {
                trades.replaceAll(QualityTrades::new);
            }
        }
    }

    private record QualityTrades(VillagerTrades.ItemListing original) implements VillagerTrades.ItemListing {
        @Override
        public MerchantOffer getOffer(@NotNull Entity trader, @NotNull RandomSource random) {
            MerchantOffer offer = this.original.getOffer(trader, random);
            if (offer == null) return null;

            ItemStack result = offer.getResult();
            if (result.isEmpty() || QualityUtil.hasQuality(result) || !QualityUtil.isValidQualityItem(result) || QualityUtil.isBlacklisted(result)) {
                return offer;
            }

            if (Math.random() >= CommonConfig.NO_QUALITY_CHANCE.get()) {
                for (int i = 0; i < 32; i++) {
                    Quality rolled = QualityUtil.getQualityForStack(result);
                    if (rolled == null) break;

                    TextColor color = rolled.color();
                    if (!color.equals(TextColor.fromLegacyFormat(ChatFormatting.DARK_RED)) && !color.equals(TextColor.fromLegacyFormat(ChatFormatting.DARK_GRAY))) { // Very bad quality filter
                        QualityUtil.setQuality(result, rolled);
                        break;
                    }
                }
            } else {
                QualityUtil.setQuality(result, Quality.NONE_QUALITY);
            }
            return offer;
        }
    }

    private record ReforgerTrades(boolean allowRare, boolean allowTreasure, int minEmeralds, int maxEmeralds, int xp) implements VillagerTrades.ItemListing {
        @Override
        public MerchantOffer getOffer(@NotNull Entity trader, @NotNull RandomSource random) {
            Player player = trader.level().getNearestPlayer(trader, 8.0);
            float luck = player != null ? player.getLuck() : 0.0F;

            QualityHelper.luckHolder.set(luck);
            try {
                List<QualityType> validTypes = new ArrayList<>();
                for (QualityType type : QualityType.values()) {
                    if (type != QualityType.NONE && !QualityConfig.QUALITY_HOLDER.getOrDefault(type.key, List.of()).isEmpty()) {
                        validTypes.add(type);
                    }
                }

                if (validTypes.isEmpty()) return null;

                QualityType rolledType = validTypes.get(random.nextInt(validTypes.size()));
                ModifierBookResult rolled = ModifierBookResult.rollBookTrade(rolledType, allowRare, allowTreasure, minEmeralds, maxEmeralds, random);
                if (rolled == null) return null;

                if (rolled.isTreasure() && player instanceof ServerPlayer serverPlayer) {
                    Reforgeable.awardAdvancement(serverPlayer, "treasure_quality");
                }

                return new MerchantOffer(new ItemCost(Items.EMERALD, rolled.emeralds()), Optional.of(new ItemCost(Items.BOOK)), rolled.book(), rolled.maxUses(), xp, 0.025F);
            } finally {
                QualityHelper.luckHolder.remove();
            }
        }
    }

    @SubscribeEvent
    public static void onVillagerTrade(TradeWithVillagerEvent event) {
        if (event.getAbstractVillager() instanceof Villager villager && villager.getVillagerData().getProfession() == RFVillagers.REFORGER.get()) {
            villager.getPersistentData().putFloat("ReforgerLuck", event.getEntity().getLuck());
        }
    }

    @SubscribeEvent
    public static void onServerAboutToStart(ServerAboutToStartEvent event) {
        if (!CommonConfig.REFORGER_STRUCTURES.get()) return;
        RegistryAccess registryAccess = event.getServer().registryAccess();
        Registry<StructureTemplatePool> templatePool = registryAccess.registryOrThrow(Registries.TEMPLATE_POOL);
        Registry<StructureProcessorList> processorList = registryAccess.registryOrThrow(Registries.PROCESSOR_LIST);

        ResourceKey<StructureProcessorList> emptyKey = ResourceKey.create(Registries.PROCESSOR_LIST, ResourceLocation.fromNamespaceAndPath("minecraft", "empty"));
        Holder<StructureProcessorList> processor = processorList.getHolderOrThrow(emptyKey);

        int weight = CommonConfig.REFORGER_STRUCTURE_WEIGHT.get();
        addBuilding(templatePool, processor, ResourceLocation.tryParse("minecraft:village/plains/houses"), "reforgeable:village/plains_reforger", weight);
        addBuilding(templatePool, processor, ResourceLocation.tryParse("minecraft:village/desert/houses"), "reforgeable:village/desert_reforger", 1);
        addBuilding(templatePool, processor, ResourceLocation.tryParse("minecraft:village/savanna/houses"), "reforgeable:village/savanna_reforger", weight);
        addBuilding(templatePool, processor, ResourceLocation.tryParse("minecraft:village/taiga/houses"), "reforgeable:village/taiga_reforger", weight);
        addBuilding(templatePool, processor, ResourceLocation.tryParse("minecraft:village/snowy/houses"), "reforgeable:village/snowy_reforger", weight);
    }

    private static void addBuilding(Registry<StructureTemplatePool> templatePool, Holder<StructureProcessorList> processorList, ResourceLocation templatePoolLocation, String structureNbt, int weight) {
        StructureTemplatePool pool = templatePool.get(templatePoolLocation);
        if (pool == null) return;

        SinglePoolElement piece = StructurePoolElement.legacy(structureNbt, processorList).apply(StructureTemplatePool.Projection.RIGID);
        StructureTemplatePoolAccessor accessor = (StructureTemplatePoolAccessor) pool;

        for (int i = 0; i < weight; i++) {
            accessor.getTemplates().add(piece);
        }

        List<Pair<StructurePoolElement, Integer>> rawTemplates = new ArrayList<>(accessor.getRawTemplates());
        rawTemplates.add(new Pair<>(piece, weight));
        accessor.setRawTemplates(rawTemplates);
    }
}