package com.devorador;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;

/** Invoca al Devorador con una estrella del Nether, solo dentro del Abismo. */
public class AltarBlock extends Block {
    public AltarBlock(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (!(level instanceof ServerLevel server)) return InteractionResult.SUCCESS;

        ItemStack held = player.getItemInHand(hand);
        String error = null;
        if (level.dimension() != Devorador.ABISMO) error = "msg.devorador.dimension";
        else if (!held.is(Items.NETHER_STAR)) error = "msg.devorador.offering";
        else if (!server.getEntitiesOfClass(Boss.class, new AABB(pos).inflate(96)).isEmpty()) error = "msg.devorador.awake";
        if (error != null) {
            player.displayClientMessage(Component.translatable(error), true);
            return InteractionResult.CONSUME;
        }

        Boss boss = Devorador.BOSS.get().create(server);
        if (boss != null) {
            boss.moveTo(0.5D, Arena.Y + 1, -12.5D, 0.0F, 0.0F);
            boss.setPersistenceRequired();
            server.addFreshEntity(boss);
            server.playSound(null, pos, SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 5.0F, 0.5F);
            if (!player.getAbilities().instabuild) held.shrink(1);
        }
        return InteractionResult.CONSUME;
    }
}
