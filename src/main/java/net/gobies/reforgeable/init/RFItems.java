package net.gobies.reforgeable.init;

import net.gobies.reforgeable.Reforgeable;
import net.gobies.reforgeable.item.ModifierBookItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class RFItems {
    public static final DeferredRegister<Item> ITEMS;
    public static final DeferredHolder<Item, Item> ModifierBook;

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }

    static {
        ITEMS = DeferredRegister.create(Registries.ITEM, Reforgeable.MOD_ID);
        ModifierBook = ITEMS.register("modifier_book", () -> new ModifierBookItem(new Item.Properties()));
    }
}