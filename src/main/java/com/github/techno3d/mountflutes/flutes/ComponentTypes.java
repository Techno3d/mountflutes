package com.github.techno3d.mountflutes.flutes;

import java.util.UUID;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

import com.github.techno3d.mountflutes.MountFlutes;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ComponentTypes {
    // The specialized DeferredRegister.DataComponents simplifies data component registration and avoids some generic inference issues with the `DataComponentType.Builder` within a `Supplier`
    public static final DeferredRegister.DataComponents REGISTRAR = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, MountFlutes.MODID);
    
    public record FluteStatus(String mobUUID, String playerUUID, boolean isSummoned) { }

    private static final Codec<FluteStatus> FLUTE_CODEC = RecordCodecBuilder.create(instance ->
        instance.group(
            Codec.STRING.fieldOf("mobUUID").forGetter(FluteStatus::mobUUID),
            Codec.STRING.fieldOf("playerUUID").forGetter(FluteStatus::playerUUID),
            Codec.BOOL.fieldOf("isSummoned").forGetter(FluteStatus::isSummoned)
        ).apply(instance, FluteStatus::new)
    );

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<FluteStatus>> FLUTE_STATUS = REGISTRAR.registerComponentType(
        "flute_status",
        builder -> builder
            .persistent(FLUTE_CODEC)
    );

    public static void register(IEventBus modBus) {
        REGISTRAR.register(modBus);
    }
}
