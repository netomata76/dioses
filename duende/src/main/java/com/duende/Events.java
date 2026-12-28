package com.duende;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.living.ShieldBlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Duende.MODID)
public class Events {
    /** Cuenta las bajas de las misiones de caza. */
    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        LivingEntity dead = event.getEntity();
        if (dead.level().isClientSide()) return;

        // Al caer el guerrero cuenta para todos los que estaban peleando
        if (dead instanceof Warrior) {
            for (Player p : dead.level().getEntitiesOfClass(Player.class, dead.getBoundingBox().inflate(48))) {
                progress(p, dead);
            }
        } else if (event.getSource().getEntity() instanceof ServerPlayer player) {
            progress(player, dead);
        }
    }

    private static void progress(Player player, LivingEntity dead) {
        CompoundTag data = Quest.data(player);
        int index = data.getInt("mision");
        if (!data.getBoolean("activa") || index >= Quest.values().length) return;
        Quest quest = Quest.values()[index];
        if (!quest.hunts(dead.getType()) || data.getInt("avance") >= quest.goal) return;
        int now = data.getInt("avance") + 1;
        data.putInt("avance", now);
        player.displayClientMessage(Component.translatable(
                now >= quest.goal ? "msg.duende.return" : "msg.duende.progress", now, quest.goal), true);
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        if (player.tickCount % 20 != 0) return;

        if (player.getItemBySlot(EquipmentSlot.FEET).is(Duende.BOOTS.get())) {
            give(player, MobEffects.MOVEMENT_SPEED, 1);
            give(player, MobEffects.JUMP, 1);
        }
        if (player.getItemBySlot(EquipmentSlot.HEAD).is(Duende.CROWN.get())) {
            give(player, MobEffects.LUCK, 1);
            give(player, MobEffects.HERO_OF_THE_VILLAGE, 1);
            give(player, MobEffects.NIGHT_VISION, 0);
        }
        for (ItemStack held : new ItemStack[]{player.getMainHandItem(), player.getOffhandItem()}) {
            int level = EnchantmentHelper.getItemEnchantmentLevel(Duende.BULWARK.get(), held);
            if (level > 0) give(player, MobEffects.DAMAGE_RESISTANCE, level - 1);
        }
    }

    private static void give(Player player, net.minecraft.world.effect.MobEffect effect, int amplifier) {
        player.addEffect(new MobEffectInstance(effect, effect == MobEffects.NIGHT_VISION ? 300 : 40, amplifier, true, false));
    }

    @SubscribeEvent
    public static void onFall(LivingFallEvent event) {
        if (event.getEntity().getItemBySlot(EquipmentSlot.FEET).is(Duende.BOOTS.get())) event.setCanceled(true);
    }

    /** Represalia: quien golpea el escudo recibe dano. */
    @SubscribeEvent
    public static void onBlock(ShieldBlockEvent event) {
        LivingEntity user = event.getEntity();
        int level = EnchantmentHelper.getItemEnchantmentLevel(Duende.REPRISAL.get(), user.getUseItem());
        if (level > 0 && event.getDamageSource().getDirectEntity() instanceof LivingEntity attacker) {
            attacker.hurt(user.damageSources().thorns(user), 3.0F * level);
        }
    }
}
