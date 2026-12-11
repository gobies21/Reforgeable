package net.gobies.reforgeable;

import com.mojang.logging.LogUtils;
import net.gobies.reforgeable.compat.curios.CuriosCompat;
import net.gobies.reforgeable.compat.curios.CuriosEvents;
import net.gobies.reforgeable.config.ClientConfig;
import net.gobies.reforgeable.config.CommonConfig;
import net.gobies.reforgeable.config.QualityConfig;
import net.gobies.reforgeable.events.QualityEvents;
import net.gobies.reforgeable.helper.QualityType;
import net.gobies.reforgeable.init.*;
import net.gobies.reforgeable.item.ModifierBookItem;
import net.gobies.reforgeable.loot.QualityLootModifier;
import net.gobies.reforgeable.network.PacketHandler;
import net.gobies.reforgeable.util.Quality;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

import java.util.List;

@Mod(Reforgeable.MOD_ID)
public class Reforgeable {
    public static final String MOD_ID = "reforgeable";
    public static final Logger LOGGER = LogUtils.getLogger();

    public Reforgeable() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        MinecraftForge.EVENT_BUS.register(this);
        RFBlocks.register(modBus);
        RFItems.register(modBus);
        RFBlockEntities.register(modBus);
        RFMenus.register(modBus);
        RFVillagers.register(modBus);
        QualityEvents.register();
        QualityLootModifier.register(modBus);
        PacketHandler.registerMessages();
        modBus.addListener(this::commonSetup);
        modBus.addListener(this::clientSetup);
        modBus.addListener(this::registerRenders);
        modBus.addListener(this::addCreativeTab);
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, CommonConfig.SPEC, "reforgeable/common.toml");
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC, "reforgeable/client.toml");
    }

    public void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(QualityConfig::loadJsonConfig);
        if (CuriosCompat.isLoaded() && CommonConfig.CURIO_QUALITIES.get()) {
            CuriosEvents.loadCompat();
        }
    }

    public void clientSetup(final FMLClientSetupEvent event) {
        event.enqueueWork(() -> RFRenders.registerScreen(event));
    }

    private void registerRenders(final EntityRenderersEvent.RegisterRenderers event) {
        RFRenders.registerRenderers(event);
    }

    private void addCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            event.accept(RFBlocks.ReforgingStationItem.get());
        } else if (CommonConfig.MODIFIER_BOOKS_CREATIVE_TAB.get() && event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            for (QualityType type : QualityType.values()) {
                if (type == QualityType.NONE) continue;

                for (Quality quality : QualityConfig.QUALITY_HOLDER.getOrDefault(type.key, List.of())) {
                    event.accept(ModifierBookItem.create(type, quality.name()));
                }
            }
        }
    }

    public static void awardAdvancement(ServerPlayer serverPlayer, String name) {
        var server = serverPlayer.getServer();
        if (server != null) {
            var advancement = server.getAdvancements().getAdvancement(new ResourceLocation(Reforgeable.MOD_ID, name));
            if (advancement != null) {
                var progress = serverPlayer.getAdvancements().getOrStartProgress(advancement);
                if (!progress.isDone()) {
                    serverPlayer.getAdvancements().award(advancement, name);
                }
            }
        }
    }

    public static void logDebug(String message) {
        if (CommonConfig.ENABLE_DEBUG.get()) {
            System.out.println(message);
        }
    }
}
