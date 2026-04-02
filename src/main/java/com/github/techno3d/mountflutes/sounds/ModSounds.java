package com.github.techno3d.mountflutes.sounds;

import com.github.techno3d.mountflutes.MountFlutes;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS = DeferredRegister.create(BuiltInRegistries.SOUND_EVENT, MountFlutes.MODID);

    public static void register(IEventBus modBus) {
        SOUND_EVENTS.register(modBus);
    }   
}
