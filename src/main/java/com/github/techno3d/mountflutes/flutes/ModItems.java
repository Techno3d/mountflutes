package com.github.techno3d.mountflutes.flutes;

import com.github.techno3d.mountflutes.MountFlutes;

import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MountFlutes.MODID);
    public static final DeferredItem<Item> HorseFlute = ITEMS.register("horse_flute", () -> new HorseFluteItem(
        new Item.Properties().stacksTo(1).component(ComponentTypes.FLUTE_STATUS.value(), new ComponentTypes.FluteStatus("", "", true))
    ));

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
    }
}
