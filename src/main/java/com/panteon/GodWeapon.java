package com.panteon;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.List;

public class GodWeapon extends SwordItem {
    private final God god;

    public GodWeapon(God god) {
        super(Tiers.NETHERITE, 5, -2.4F, new Item.Properties().rarity(Rarity.EPIC).fireResistant());
        this.god = god;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel server) {
            switch (god) {
                case TLALOC -> Powers.lightning(server, player, player.pick(40.0D, 0.0F, false).getLocation(), 14.0F);
                case HUITZILOPOCHTLI -> Powers.fireLine(server, player, player.getEyePosition(), player.getLookAngle(), 10.0F);
                case KUKULKAN -> wind(server, player);
                case AH_PUCH -> harvest(server, player);
            }
            player.getCooldowns().addCooldown(this, god == God.AH_PUCH ? 160 : 80);
            stack.hurtAndBreak(2, player, p -> p.broadcastBreakEvent(hand));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    /** Impulso hacia delante, caida lenta y empujon a los enemigos. */
    private void wind(ServerLevel level, Player player) {
        for (LivingEntity e : around(level, player, 6.0D)) {
            Vec3 away = e.position().subtract(player.position()).normalize();
            e.setDeltaMovement(away.x * 1.5D, 0.7D, away.z * 1.5D);
            e.hurtMarked = true;
        }
        Vec3 look = player.getLookAngle();
        player.setDeltaMovement(look.x * 1.6D, look.y * 1.0D + 0.5D, look.z * 1.6D);
        player.hurtMarked = true;
        player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 100, 0));
        level.sendParticles(ParticleTypes.CLOUD, player.getX(), player.getY() + 1, player.getZ(), 80, 2, 0.5, 2, 0.05);
        level.playSound(null, player.blockPosition(), SoundEvents.ENDER_DRAGON_FLAP, SoundSource.PLAYERS, 1.0F, 1.2F);
    }

    /** Roba vida a todo lo que este cerca. */
    private void harvest(ServerLevel level, Player player) {
        for (LivingEntity e : around(level, player, 7.0D)) {
            if (e.hurt(level.damageSources().indirectMagic(player, player), 8.0F)) {
                player.heal(3.0F);
                e.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, 0), player);
                level.sendParticles(ParticleTypes.SOUL, e.getX(), e.getY() + 1, e.getZ(), 15, 0.4, 0.5, 0.4, 0.02);
            }
        }
        level.playSound(null, player.blockPosition(), SoundEvents.WITHER_SHOOT, SoundSource.PLAYERS, 1.0F, 0.7F);
    }

    private List<LivingEntity> around(Level level, Player player, double range) {
        return level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(range),
                e -> e != player && e.isAlive() && !(e instanceof Player));
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.panteon." + god.id));
    }
}
