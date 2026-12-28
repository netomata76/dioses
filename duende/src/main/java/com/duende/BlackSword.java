package com.duende;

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
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class BlackSword extends SwordItem {
    public BlackSword() {
        super(Tiers.NETHERITE, 8, -2.5F, new Item.Properties().rarity(Rarity.EPIC).fireResistant());
    }

    public static ItemStack enchanted() {
        ItemStack stack = new ItemStack(Duende.SWORD.get());
        stack.enchant(Duende.SHADOW.get(), 3);
        stack.enchant(Duende.SLASH.get(), 3);
        stack.enchant(Enchantments.SHARPNESS, 5);
        stack.enchant(Enchantments.SWEEPING_EDGE, 3);
        stack.enchant(Enchantments.UNBREAKING, 3);
        stack.enchant(Enchantments.MENDING, 1);
        return stack;
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        int level = EnchantmentHelper.getItemEnchantmentLevel(Duende.SHADOW.get(), stack);
        if (level > 0 && !attacker.level().isClientSide()) {
            target.addEffect(new MobEffectInstance(MobEffects.WITHER, 40 + 20 * level, 1), attacker);
            attacker.heal(level);
        }
        return super.hurtEnemy(stack, target, attacker);
    }

    /** Tajo Oscuro: una onda que avanza hacia donde miras. */
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        int power = EnchantmentHelper.getItemEnchantmentLevel(Duende.SLASH.get(), stack);
        // con el escudo en la otra mano, agacharse deja bloquear en vez de lanzar el tajo
        if (power == 0 || player.isShiftKeyDown()) return InteractionResultHolder.pass(stack);

        if (level instanceof ServerLevel server) {
            Set<LivingEntity> hit = new HashSet<>();
            for (int i = 2; i <= 8 + 2 * power; i++) {
                Vec3 p = player.getEyePosition().add(player.getLookAngle().scale(i));
                server.sendParticles(ParticleTypes.SWEEP_ATTACK, p.x, p.y, p.z, 1, 0, 0, 0, 0);
                server.sendParticles(ParticleTypes.SMOKE, p.x, p.y, p.z, 15, 0.6, 0.3, 0.6, 0.01);
                hit.addAll(server.getEntitiesOfClass(LivingEntity.class, new AABB(p, p).inflate(1.3D),
                        e -> e != player && e.isAlive() && !(e instanceof Player) && !(e instanceof Goblin)));
            }
            for (LivingEntity e : hit) e.hurt(server.damageSources().indirectMagic(player, player), 8.0F + 4.0F * power);
            server.playSound(null, player.blockPosition(), SoundEvents.WITHER_SHOOT, SoundSource.PLAYERS, 0.7F, 1.4F);
            player.getCooldowns().addCooldown(this, 80);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.duende.espada_negra"));
    }
}
