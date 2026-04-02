package com.github.techno3d.mountflutes.flutes;

import com.github.techno3d.mountflutes.MountFlutes;
import com.github.techno3d.mountflutes.sounds.ModSounds;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.horse.Donkey;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.entity.animal.horse.Mule;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MountFlutes.MODID);
    // public static final DeferredItem<Item> HorseFlute = ITEMS.register("horse_flute", () -> new HorseFluteItem(
    //     new Item.Properties().stacksTo(1).component(ComponentTypes.FLUTE_STATUS.value(), new ComponentTypes.FluteStatus("", "", true))
    // ));

    public static final DeferredItem<Item> HorseFlute = ITEMS.register("horse_flute", () -> new AbstractFluteItem<Horse>(
        new Item.Properties()
            .stacksTo(1)
            .component(ComponentTypes.FLUTE_STATUS.value(), new ComponentTypes.FluteStatus("", "", true))
            // .component(ItemCooldowns, null)
    ) {
        @Override
        public Horse summonEntity(Level level) {
            return new Horse(EntityType.HORSE, level);
        }

        @Override
        public String unLinkedTooltip() {
            return "tooltip.mountflutes.horseflute_unregistered.tooltip";
        }

        @Override
        public String linkedTooltip() {
            return "tooltip.mountflutes.horseflute_registered.tooltip";
        }

        @Override
        public boolean canlink(ItemStack stack, Player player, Entity entity) {
            return entity.getType().equals(EntityType.HORSE)
                && stack.get(ComponentTypes.FLUTE_STATUS).playerUUID().isEmpty()
                && ((Horse)entity).getOwnerUUID() != null 
                && ((Horse)entity).getOwnerUUID().equals(player.getUUID());
        }

        @Override
        public Holder<SoundEvent> soundToPlay() {
            return ModSounds.FLUTE_SOUND;
        }
        
    });

    public static final DeferredItem<Item> DonkeyFlute = ITEMS.register("donkey_flute", () -> new AbstractFluteItem<Donkey>(
        new Item.Properties().stacksTo(1).component(ComponentTypes.FLUTE_STATUS.value(), new ComponentTypes.FluteStatus("", "", true))
    ) {
        @Override
        public Donkey summonEntity(Level level) {
            return new Donkey(EntityType.DONKEY, level);
        }

        @Override
        public String unLinkedTooltip() {
            return "tooltip.mountflutes.donkeyflute_unlinked.tooltip";
        }

        @Override
        public String linkedTooltip() {
            return "tooltip.mountflutes.donkeyflute_linked.tooltip";
        }

        @Override
        public Holder<SoundEvent> soundToPlay() {
            return ModSounds.FLUTE_SOUND;
        }

        @Override
        public boolean canlink(ItemStack stack, Player player, Entity entity) {
            return entity.getType().equals(EntityType.DONKEY)
                && stack.get(ComponentTypes.FLUTE_STATUS).playerUUID().isEmpty()
                && ((Donkey)entity).getOwnerUUID() != null 
                && ((Donkey)entity).getOwnerUUID().equals(player.getUUID());
        }
        
    });

    public static final DeferredItem<Item> MuleFlute = ITEMS.register("mule_flute", () -> new AbstractFluteItem<Mule>(
        new Item.Properties().stacksTo(1).component(ComponentTypes.FLUTE_STATUS.value(), new ComponentTypes.FluteStatus("", "", true))
    ) {
        @Override
        public Mule summonEntity(Level level) {
            return new Mule(EntityType.MULE, level);
        }

        @Override
        public String unLinkedTooltip() {
            return "tooltip.mountflutes.muleflute_unlinked.tooltip";
        }

        @Override
        public String linkedTooltip() {
            return "tooltip.mountflutes.muleflute_linked.tooltip";
        }

        @Override
        public Holder<SoundEvent> soundToPlay() {
            return ModSounds.FLUTE_SOUND;
        }

        @Override
        public boolean canlink(ItemStack stack, Player player, Entity entity) {
            return entity.getType().equals(EntityType.MULE)
                && stack.get(ComponentTypes.FLUTE_STATUS).playerUUID().isEmpty()
                && ((Mule)entity).getOwnerUUID() != null 
                && ((Mule)entity).getOwnerUUID().equals(player.getUUID());
        }
        
    });

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
    }
}
