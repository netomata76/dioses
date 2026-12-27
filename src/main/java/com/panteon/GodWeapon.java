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
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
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

    /** El arma tal como la suelta el dios: cada una con encantamientos distintos. */
    public static ItemStack enchanted(God god) {
        ItemStack stack = new ItemStack(Panteon.WEAPONS.get(god).get());
        stack.enchant(Panteon.ENCHANTS.get(god).get(), 1);
        stack.enchant(Enchantments.UNBREAKING, 3);
        switch (god) {
            case TLALOC -> {
                stack.enchant(Enchantments.SHARPNESS, 4);
                stack.enchant(Enchantments.MOB_LOOTING, 2);
                stack.enchant(Enchantments.MENDING, 1);
            }
            case HUITZILOPOCHTLI -> {
                stack.enchant(Enchantments.SHARPNESS, 5);
                stack.enchant(Enchantments.FIRE_ASPECT, 2);
                stack.enchant(Enchantments.SWEEPING_EDGE, 3);
            }
            case KUKULKAN -> {
                stack.enchant(Enchantments.SHARPNESS, 4);
                stack.enchant(Enchantments.KNOCKBACK, 2);
                stack.enchant(Enchantments.MOB_LOOTING, 3);
            }
            case AH_PUCH -> {
                stack.enchant(Enchantments.SMITE, 5);
                stack.enchant(Enchantments.SWEEPING_EDGE, 2);
                stack.enchant(Enchantments.MENDING, 1);
            }
            case THOR -> {
                stack.enchant(Enchantments.SHARPNESS, 5);
                stack.enchant(Enchantments.KNOCKBACK, 2);
                stack.enchant(Enchantments.MENDING, 1);
            }
            case ODIN -> {
                stack.enchant(Enchantments.SHARPNESS, 5);
                stack.enchant(Enchantments.MOB_LOOTING, 3);
                stack.enchant(Enchantments.MENDING, 1);
            }
            case LOKI -> {
                stack.enchant(Enchantments.SHARPNESS, 4);
                stack.enchant(Enchantments.FIRE_ASPECT, 2);
                stack.enchant(Enchantments.MOB_LOOTING, 3);
            }
            case HEL -> {
                stack.enchant(Enchantments.SMITE, 4);
                stack.enchant(Enchantments.SWEEPING_EDGE, 3);
                stack.enchant(Enchantments.MENDING, 1);
            }
        }
        return stack;
    }

    private int power(ItemStack stack) {
        return EnchantmentHelper.getItemEnchantmentLevel(Panteon.ENCHANTS.get(god).get(), stack);
    }

    /** Efecto al golpear, solo con el encantamiento exclusivo. */
    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        int level = power(stack);
        if (level > 0 && !attacker.level().isClientSide()) {
            switch (god) {
                case TLALOC -> target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40 * level, 1), attacker);
                case HUITZILOPOCHTLI -> {
                    target.setSecondsOnFire(2 * level);
                    attacker.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 40 * level, 0));
                }
                case KUKULKAN -> target.addEffect(new MobEffectInstance(MobEffects.POISON, 40 * level, 1), attacker);
                case AH_PUCH -> attacker.heal(level);
                case THOR -> target.knockback(0.5D * level, attacker.getX() - target.getX(), attacker.getZ() - target.getZ());
                case ODIN -> {
                    target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0), attacker);
                    target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 40 * level, 0), attacker);
                }
                case LOKI -> target.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 60 * level, 0), attacker);
                case HEL -> target.setTicksFrozen(target.getTicksRequiredToFreeze() + 60 * level);
            }
        }
        return super.hurtEnemy(stack, target, attacker);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel server) {
            int power = power(stack);
            switch (god) {
                case TLALOC -> Powers.lightning(server, player, player.pick(40.0D, 0.0F, false).getLocation(), 14.0F + 4.0F * power);
                case HUITZILOPOCHTLI -> Powers.fireLine(server, player, player.getEyePosition(), player.getLookAngle(), 10.0F + 3.0F * power);
                case KUKULKAN -> wind(server, player, power);
                case AH_PUCH -> harvest(server, player, power);
                case THOR -> {
                    Powers.lightning(server, player, player.pick(40.0D, 0.0F, false).getLocation(), 12.0F + 3.0F * power);
                    for (LivingEntity e : around(server, player, 5.0D + power)) {
                        e.knockback(1.5D, player.getX() - e.getX(), player.getZ() - e.getZ());
                        e.hurt(server.damageSources().indirectMagic(player, player), 6.0F);
                    }
                }
                case ODIN -> spear(server, player, power);
                case LOKI -> blink(server, player, power);
                case HEL -> blizzard(server, player, power);
            }
            player.getCooldowns().addCooldown(this, god == God.AH_PUCH ? 160 : 80);
            stack.hurtAndBreak(2, player, p -> p.broadcastBreakEvent(hand));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    /** Impulso hacia delante, caida lenta y empujon a los enemigos. */
    private void wind(ServerLevel level, Player player, int power) {
        for (LivingEntity e : around(level, player, 6.0D + power)) {
            Vec3 away = e.position().subtract(player.position()).normalize();
            e.setDeltaMovement(away.x * 1.5D, 0.7D, away.z * 1.5D);
            e.hurtMarked = true;
        }
        Vec3 look = player.getLookAngle();
        player.setDeltaMovement(look.x * (1.6D + 0.3D * power), look.y + 0.5D, look.z * (1.6D + 0.3D * power));
        player.hurtMarked = true;
        player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 100, 0));
        level.sendParticles(ParticleTypes.CLOUD, player.getX(), player.getY() + 1, player.getZ(), 80, 2, 0.5, 2, 0.05);
        level.playSound(null, player.blockPosition(), SoundEvents.ENDER_DRAGON_FLAP, SoundSource.PLAYERS, 1.0F, 1.2F);
    }

    /** Roba vida a todo lo que este cerca. */
    private void harvest(ServerLevel level, Player player, int power) {
        for (LivingEntity e : around(level, player, 7.0D + power)) {
            if (e.hurt(level.damageSources().indirectMagic(player, player), 8.0F)) {
                player.heal(3.0F + power);
                e.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, 0), player);
                level.sendParticles(ParticleTypes.SOUL, e.getX(), e.getY() + 1, e.getZ(), 15, 0.4, 0.5, 0.4, 0.02);
            }
        }
        level.playSound(null, player.blockPosition(), SoundEvents.WITHER_SHOOT, SoundSource.PLAYERS, 1.0F, 0.7F);
    }

    private void spear(ServerLevel level, Player player, int power) {
        Vec3 start = player.getEyePosition();
        double reach = player.pick(30.0D, 0.0F, false).getLocation().distanceTo(start);
        java.util.Set<LivingEntity> hits = new java.util.HashSet<>();
        for (double d = 1.0D; d <= reach; d += 0.8D) {
            Vec3 p = start.add(player.getLookAngle().scale(d));
            level.sendParticles(ParticleTypes.END_ROD, p.x, p.y, p.z, 1, 0, 0, 0, 0);
            hits.addAll(level.getEntitiesOfClass(LivingEntity.class, new net.minecraft.world.phys.AABB(p, p).inflate(0.7D),
                    e -> e != player && e.isAlive()));
        }
        for (LivingEntity e : hits) e.hurt(level.damageSources().indirectMagic(player, player), 14.0F + 4.0F * power);
        level.playSound(null, player.blockPosition(), SoundEvents.TRIDENT_THROW, SoundSource.PLAYERS, 1.0F, 1.0F);
    }

    private void blink(ServerLevel level, Player player, int power) {
        level.sendParticles(ParticleTypes.WITCH, player.getX(), player.getY() + 1, player.getZ(), 40, 0.4, 0.8, 0.4, 0);
        // busca hacia atras el primer sitio libre para no quedar dentro de un muro
        for (double d = 8.0D + 2.0D * power; d >= 1.0D; d -= 0.5D) {
            Vec3 to = player.position().add(player.getLookAngle().scale(d));
            if (level.noCollision(player, player.getBoundingBox().move(to.subtract(player.position())))) {
                player.teleportTo(to.x, to.y, to.z);
                player.resetFallDistance();
                break;
            }
        }
        player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 60 + 40 * power, 0));
        level.playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, 1.2F);
    }

    private void blizzard(ServerLevel level, Player player, int power) {
        for (LivingEntity e : around(level, player, 7.0D + power)) {
            e.setTicksFrozen(e.getTicksRequiredToFreeze() + 100);
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 2), player);
            e.hurt(level.damageSources().indirectMagic(player, player), 7.0F + 2.0F * power);
        }
        level.sendParticles(ParticleTypes.SNOWFLAKE, player.getX(), player.getY() + 1, player.getZ(), 300, 4, 1, 4, 0.05);
        level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_HURT_FREEZE, SoundSource.PLAYERS, 1.0F, 0.7F);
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
