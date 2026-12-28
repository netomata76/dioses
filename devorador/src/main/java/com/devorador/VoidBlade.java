package com.devorador;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.List;

public class VoidBlade extends SwordItem {
    public VoidBlade() {
        super(Tiers.NETHERITE, 10, -2.2F, new Item.Properties().rarity(Rarity.EPIC).fireResistant());
    }

    public static ItemStack enchanted() {
        ItemStack stack = new ItemStack(Devorador.WEAPON.get());
        stack.enchant(Devorador.CORTE.get(), 3);
        stack.enchant(Devorador.SED.get(), 3);
        stack.enchant(Devorador.SINGULARIDAD.get(), 3);
        stack.enchant(Devorador.PASO.get(), 2);
        stack.enchant(Enchantments.SHARPNESS, 6);
        stack.enchant(Enchantments.MOB_LOOTING, 4);
        stack.enchant(Enchantments.UNBREAKING, 5);
        stack.enchant(Enchantments.MENDING, 1);
        return stack;
    }

    private static int level(ItemStack stack, Enchantment enchantment) {
        return EnchantmentHelper.getItemEnchantmentLevel(enchantment, stack);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (!attacker.level().isClientSide()) {
            int cut = level(stack, Devorador.CORTE.get());
            if (cut > 0) {
                // dano extra segun la vida maxima del enemigo
                float extra = Math.min(target.getMaxHealth() * 0.02F * cut, 25.0F);
                target.invulnerableTime = 0;
                target.hurt(attacker.damageSources().indirectMagic(attacker, attacker), extra);
            }
            int thirst = level(stack, Devorador.SED.get());
            if (thirst > 0) attacker.heal(thirst * 1.0F);
        }
        return super.hurtEnemy(stack, target, attacker);
    }

    /** Clic derecho: singularidad. Agachado: paso astral. */
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        boolean dash = player.isShiftKeyDown();
        int power = level(stack, dash ? Devorador.PASO.get() : Devorador.SINGULARIDAD.get());
        if (power == 0) return InteractionResultHolder.pass(stack);

        if (level instanceof ServerLevel server) {
            if (dash) dash(server, player, power);
            else singularity(server, player, power);
            player.getCooldowns().addCooldown(this, dash ? 60 : 160);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    private void singularity(ServerLevel level, Player player, int power) {
        Vec3 point = player.pick(24.0D, 0.0F, false).getLocation();
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class,
                new net.minecraft.world.phys.AABB(point, point).inflate(4.0D + power),
                e -> e != player && e.isAlive() && !(e instanceof Player))) {
            Vec3 in = point.subtract(e.position()).normalize().scale(1.2D);
            if (!(e instanceof Boss)) {
                e.setDeltaMovement(in);
                e.hurtMarked = true;
            }
            e.hurt(level.damageSources().indirectMagic(player, player), 10.0F + 6.0F * power);
        }
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, point.x, point.y + 1, point.z, 300, 1.5, 1.5, 1.5, 0.1);
        level.sendParticles(ParticleTypes.EXPLOSION, point.x, point.y + 1, point.z, 8, 1.5, 1.0, 1.5, 0);
        level.playSound(null, player.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 1.0F, 1.2F);
    }

    private void dash(ServerLevel level, Player player, int power) {
        level.sendParticles(ParticleTypes.PORTAL, player.getX(), player.getY() + 1, player.getZ(), 60, 0.4, 0.8, 0.4, 0.1);
        for (double d = 8.0D + 6.0D * power; d >= 1.0D; d -= 0.5D) {
            Vec3 to = player.position().add(player.getLookAngle().scale(d));
            if (level.noCollision(player, player.getBoundingBox().move(to.subtract(player.position())))) {
                player.teleportTo(to.x, to.y, to.z);
                player.resetFallDistance();
                break;
            }
        }
        level.playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, 0.8F);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.devorador.filo"));
        tooltip.add(Component.translatable("tooltip.devorador.filo2"));
    }
}
