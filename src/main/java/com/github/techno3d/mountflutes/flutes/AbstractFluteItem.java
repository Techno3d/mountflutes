package com.github.techno3d.mountflutes.flutes;

import java.util.List;
import java.util.UUID;

import com.github.techno3d.mountflutes.flutes.ComponentTypes.FluteStatus;
import com.github.techno3d.mountflutes.particles.ModParticles;
import com.github.techno3d.mountflutes.sounds.ModSounds;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.EnderpearlItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;

public abstract class AbstractFluteItem<T extends LivingEntity> extends Item {
    public AbstractFluteItem(Properties properties) {
        super(properties);
    }

    public abstract T summonEntity(Level level);
    public abstract String unLinkedTooltip();
    public abstract String linkedTooltip();
    public abstract Holder<SoundEvent> soundToPlay();
    public abstract boolean canlink(ItemStack stack, Player player, Entity entity);
    
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand usedHand) {
        ItemStack stack = player.getItemInHand(usedHand);
        if(!level.isClientSide() && !stack.get(ComponentTypes.FLUTE_STATUS).playerUUID().isEmpty()) {
            FluteStatus status = stack.get(ComponentTypes.FLUTE_STATUS);

            if(status.isSummoned()) {
                // Unsummon if summoned
                // Hopefully these entities are always living
                Entity entity = ((ServerLevel)level).getEntity(UUID.fromString(status.mobUUID()));
                if(!(entity instanceof LivingEntity)) {
                    return InteractionResultHolder.pass(stack);
                }
                LivingEntity livingEntity = (LivingEntity)entity;
                livingEntity.ejectPassengers();
                CompoundTag originalNBT = new CompoundTag();
                if(!livingEntity.save(originalNBT)) {
                    return InteractionResultHolder.pass(stack);
                }
                stack.set(DataComponents.ENTITY_DATA, CustomData.of(originalNBT));
                stack.set(ComponentTypes.FLUTE_STATUS, new FluteStatus(status.mobUUID(), status.playerUUID(), false));
                ((ServerLevel) level).sendParticles(ModParticles.SUMMONING_PARTICLES.get(), livingEntity.getX(), livingEntity.getY()+0.25, livingEntity.getZ(), 1, 0, 0, 0, 0);
                ((ServerLevel) level).sendParticles(ParticleTypes.POOF, livingEntity.getX(), livingEntity.getY()+1, livingEntity.getZ(), 1, 0, 0, 0, 0);
                livingEntity.remove(RemovalReason.DISCARDED);
            } else {
                // Summon if non existent
                CustomData nbt = stack.get(DataComponents.ENTITY_DATA);
                T livingEntity = summonEntity(level);
                livingEntity.load(nbt.copyTag());
                stack.set(DataComponents.ENTITY_DATA, null);
                stack.set(ComponentTypes.FLUTE_STATUS, new FluteStatus(status.mobUUID(), status.playerUUID(), true));
                livingEntity.setPos(player.getX() + Math.cos(Math.toRadians(player.yHeadRot) + Math.PI/2.0), player.getY(), player.getZ() + Math.sin(Math.toRadians(player.yHeadRot) + Math.PI/2.0));
                ((ServerLevel) level).sendParticles(ModParticles.SUMMONING_PARTICLES.get(), livingEntity.getX(), livingEntity.getY()+0.25, livingEntity.getZ(), 1, 0, 0, 0, 0);
                // ((ServerLevel) level).sendParticles(new ItemParticleOption(ParticleTypes.ITEM, stack), livingEntity.getX(), livingEntity.getY(), livingEntity.getZ(), 1, 0, 0, 0, 1);
                level.addFreshEntity(livingEntity);
            }
            level.playSound(null, player.getX(), player.getY(), player.getZ(), soundToPlay(), SoundSource.PLAYERS, 1, 1);
        }
        player.getCooldowns().addCooldown(this, 20);
        return InteractionResultHolder.success(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents,
            TooltipFlag tooltipFlag) {
        String playerUUID = stack.get(ComponentTypes.FLUTE_STATUS).playerUUID();
        if(!playerUUID.isBlank()) {
            tooltipComponents.add(Component.translatable(linkedTooltip()).append(context.level().getPlayerByUUID(UUID.fromString(playerUUID)).getDisplayName()));
        } else {
            tooltipComponents.add(Component.translatable(unLinkedTooltip()));
        }
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
    }
}
