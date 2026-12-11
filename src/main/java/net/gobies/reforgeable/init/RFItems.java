package net.gobies.reforgeable.init;

import net.gobies.reforgeable.Reforgeable;
import net.gobies.reforgeable.item.ModifierBookItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class RFItems {
    public static final DeferredRegister<Item> ITEMS;
    public static final RegistryObject<Item> ModifierBook;

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }

    static {
        ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, Reforgeable.MOD_ID);
        ModifierBook = ITEMS.register("modifier_book", () -> new ModifierBookItem(new Item.Properties()));
    }
}
