package net.gobies.reforgeable.init;

import com.google.common.collect.ImmutableSet;
import net.gobies.reforgeable.Reforgeable;
import net.gobies.reforgeable.config.CommonConfig;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class RFVillagers {
    public static final DeferredRegister<PoiType> POI_TYPES;
    public static final DeferredRegister<VillagerProfession> VILLAGER_PROFESSIONS;
    public static final RegistryObject<PoiType> REFORGER_POI;
    public static final RegistryObject<VillagerProfession> REFORGER;

    public static void register(IEventBus eventBus) {
        POI_TYPES.register(eventBus);
        VILLAGER_PROFESSIONS.register(eventBus);
    }

    static {
        POI_TYPES = DeferredRegister.create(ForgeRegistries.POI_TYPES, Reforgeable.MOD_ID);
        VILLAGER_PROFESSIONS = DeferredRegister.create(ForgeRegistries.VILLAGER_PROFESSIONS, Reforgeable.MOD_ID);
        REFORGER_POI = POI_TYPES.register("reforger_poi", () -> new PoiType(ImmutableSet.copyOf(RFBlocks.ReforgingStation.get().getStateDefinition().getPossibleStates()), 1, 1));
        REFORGER = VILLAGER_PROFESSIONS.register("reforger", () -> new VillagerProfession("reforger", holder -> CommonConfig.ENABLE_REFORGER.get() && holder.get() == REFORGER_POI.get(), holder -> CommonConfig.ENABLE_REFORGER.get() && holder.get() == REFORGER_POI.get(), ImmutableSet.of(), ImmutableSet.of(), SoundEvents.ANVIL_USE));
    }
}