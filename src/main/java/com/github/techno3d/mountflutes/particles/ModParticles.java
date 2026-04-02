package com.github.techno3d.mountflutes.particles;

import java.util.function.Supplier;

import com.github.techno3d.mountflutes.MountFlutes;

import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

@EventBusSubscriber(modid = MountFlutes.MODID, value = Dist.CLIENT)
public class ModParticles {
    public static final DeferredRegister<ParticleType<?>> REGISTRAR = DeferredRegister.create(BuiltInRegistries.PARTICLE_TYPE, MountFlutes.MODID);

    public static final Supplier<SimpleParticleType> SUMMONING_PARTICLES = REGISTRAR.register(
        "summoning_particles", 
        () -> new SimpleParticleType(false)
    );

    public static void register(IEventBus eventBus) {
        REGISTRAR.register(eventBus);
    }

    @SubscribeEvent
    public static void registerParticleProviders(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ModParticles.SUMMONING_PARTICLES.get(), SpawningParticleProvider::new);
    }
}
