package com.github.techno3d.mountflutes.flutes;

import java.util.List;
import java.util.UUID;

import com.github.techno3d.mountflutes.MountFlutes;
import com.github.techno3d.mountflutes.flutes.ComponentTypes.FluteStatus;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

public class HorseFluteItem extends Item {
    public HorseFluteItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand usedHand) {
        ItemStack stack = player.getItemInHand(usedHand);
        if(!level.isClientSide() && !stack.get(ComponentTypes.FLUTE_STATUS).playerUUID().isEmpty()) {
            FluteStatus status = stack.get(ComponentTypes.FLUTE_STATUS);

            if(status.isSummoned()) {
                // Unsummon if summoned
                MountFlutes.LOGGER.info("Summoned!");
                // Hopefully these entities are always living
                Entity entity = ((ServerLevel)level).getEntity(UUID.fromString(status.mobUUID()));
                if(!(entity instanceof LivingEntity)) {
                    return InteractionResultHolder.pass(stack);
                }
                LivingEntity horse = (LivingEntity)entity;
                horse.ejectPassengers();
                CompoundTag originalNBT = new CompoundTag();
                if(!horse.save(originalNBT)) {
                    return InteractionResultHolder.pass(stack);
                }
                stack.set(DataComponents.ENTITY_DATA, CustomData.of(originalNBT));
                stack.set(ComponentTypes.FLUTE_STATUS, new FluteStatus(status.mobUUID(), status.playerUUID(), false));
                horse.remove(RemovalReason.DISCARDED);
            } else {
                // Summon if non existent
                CustomData nbt = stack.get(DataComponents.ENTITY_DATA);
                LivingEntity horse = new Horse(EntityType.HORSE, level);
                horse.load(nbt.copyTag());
                stack.set(DataComponents.ENTITY_DATA, null);
                stack.set(ComponentTypes.FLUTE_STATUS, new FluteStatus(status.mobUUID(), status.playerUUID(), true));
                horse.setPos(player.getPosition(0));
                level.addFreshEntity(horse);
            }
        }
        return InteractionResultHolder.success(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents,
            TooltipFlag tooltipFlag) {
        String playerUUID = stack.get(ComponentTypes.FLUTE_STATUS).playerUUID();
        if(!playerUUID.isBlank()) {
            tooltipComponents.add(Component.translatable("tooltip.mountflutes.horseflute_registered.tooltip"));
            tooltipComponents.add(context.level().getPlayerByUUID(UUID.fromString(playerUUID)).getDisplayName());
        } else {
            tooltipComponents.add(Component.translatable("tooltip.mountflutes.horseflute_unregistered.tooltip"));
        }
        // tooltipComponents.add(Component.literal("" + stack.get(ComponentTypes.FLUTE_STATUS).playerName()));
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
    }
}
