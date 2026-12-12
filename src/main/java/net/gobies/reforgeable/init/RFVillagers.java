package net.gobies.reforgeable.init;

import com.google.common.collect.ImmutableSet;
import net.gobies.reforgeable.Reforgeable;
import net.gobies.reforgeable.config.CommonConfig;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class RFVillagers {
    public static final DeferredRegister<PoiType> POI_TYPES;
    public static final DeferredRegister<VillagerProfession> VILLAGER_PROFESSIONS;
    public static final DeferredHolder<PoiType, PoiType> REFORGER_POI;
    public static final DeferredHolder<VillagerProfession, VillagerProfession> REFORGER;

    public static void register(IEventBus eventBus) {
        POI_TYPES.register(eventBus);
        VILLAGER_PROFESSIONS.register(eventBus);
    }

    static {
        POI_TYPES = DeferredRegister.create(Registries.POINT_OF_INTEREST_TYPE, Reforgeable.MOD_ID);
        VILLAGER_PROFESSIONS = DeferredRegister.create(Registries.VILLAGER_PROFESSION, Reforgeable.MOD_ID);
        REFORGER_POI = POI_TYPES.register("reforger_poi", () -> new PoiType(ImmutableSet.copyOf(RFBlocks.ReforgingStation.get().getStateDefinition().getPossibleStates()), 1, 1));
        REFORGER = VILLAGER_PROFESSIONS.register("reforger", () -> new VillagerProfession("reforger", holder -> CommonConfig.ENABLE_REFORGER.get() && holder.is(REFORGER_POI.getKey()), holder -> CommonConfig.ENABLE_REFORGER.get() && holder.is(REFORGER_POI.getKey()), ImmutableSet.of(), ImmutableSet.of(), SoundEvents.ANVIL_USE));
    }
}