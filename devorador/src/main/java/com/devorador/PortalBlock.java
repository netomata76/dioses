package com.devorador;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Lleva al Abismo con la llave, y dentro del Abismo regresa al punto de partida. */
public class PortalBlock extends Block {
    public PortalBlock(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player user,
                                 InteractionHand hand, BlockHitResult hit) {
        if (!(user instanceof ServerPlayer player)) return InteractionResult.SUCCESS;

        CompoundTag data = player.getPersistentData();
        if (level.dimension() == Devorador.ABISMO) {
            ServerLevel home = player.server.overworld();
            BlockPos back = data.contains("devoradorRegreso")
                    ? BlockPos.of(data.getLong("devoradorRegreso")) : home.getSharedSpawnPos();
            player.teleportTo(home, back.getX() + 0.5D, back.getY(), back.getZ() + 0.5D, player.getYRot(), 0.0F);
        } else if (!player.getItemInHand(hand).is(Devorador.KEY.get())) {
            player.displayClientMessage(Component.translatable("msg.devorador.key"), true);
            return InteractionResult.CONSUME;
        } else {
            ServerLevel abyss = player.server.getLevel(Devorador.ABISMO);
            if (abyss == null) return InteractionResult.CONSUME;
            if (level.dimension() == Level.OVERWORLD) {
                data.putLong("devoradorRegreso", player.blockPosition().asLong());
            } else {
                data.remove("devoradorRegreso");
            }
            Arena.enter(player, abyss);
        }
        player.playNotifySound(SoundEvents.PORTAL_TRAVEL, SoundSource.PLAYERS, 0.4F, 1.0F);
        return InteractionResult.CONSUME;
    }
}
