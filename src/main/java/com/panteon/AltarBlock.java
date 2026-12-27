package com.panteon;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;

public class AltarBlock extends Block {
    private final God god;

    public AltarBlock(God god, Properties properties) {
        super(properties);
        this.god = god;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (!(level instanceof ServerLevel server)) return InteractionResult.SUCCESS;

        ItemStack held = player.getItemInHand(hand);
        if (!held.is(god.offering())) {
            player.displayClientMessage(Component.translatable("msg.panteon.offering",
                    god.offering().getDescription()), true);
            return InteractionResult.CONSUME;
        }
        if (!server.getEntitiesOfClass(GodBoss.class, new AABB(pos).inflate(32), b -> b.getGod() == god).isEmpty()) {
            player.displayClientMessage(Component.translatable("msg.panteon.awake"), true);
            return InteractionResult.CONSUME;
        }

        GodBoss boss = Panteon.BOSSES.get(god).get().create(server);
        if (boss != null) {
            boss.moveTo(pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D, 180.0F, 0.0F);
            boss.setPersistenceRequired();
            server.addFreshEntity(boss);
            server.playSound(null, pos, SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.HOSTILE, 3.0F, 0.7F);
            if (!player.getAbilities().instabuild) held.shrink(1);
        }
        return InteractionResult.CONSUME;
    }
}
