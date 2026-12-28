package com.devorador;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Devorador.MODID)
public class Events {
    private static final String SAFE = "devoradorSuelo";

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        if (player.tickCount % 20 == 0 && fullSet(player)) {
            player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 300, 0, true, false));
            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 60, 0, true, false));
            if (!player.onGround()) {
                player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 60, 0, true, false));
            }
        }

        // Quien cae al vacio del Abismo vuelve al ultimo suelo que piso, herido pero con sus cosas
        if (player.level().dimension() != Devorador.ABISMO || player.isSpectator()) return;
        if (player.onGround() && player.tickCount % 10 == 0) {
            player.getPersistentData().putLong(SAFE, player.blockPosition().asLong());
        }
        if (player.getY() > 5.0D) return;
        BlockPos safe = player.getPersistentData().contains(SAFE)
                ? BlockPos.of(player.getPersistentData().getLong(SAFE)) : new BlockPos(0, Arena.Y + 1, 38);
        if (player.level().getBlockState(safe.below()).isAir()) safe = new BlockPos(0, Arena.Y + 1, 38);
        player.teleportTo(safe.getX() + 0.5D, safe.getY() + 1, safe.getZ() + 0.5D);
        player.resetFallDistance();
        player.hurt(player.damageSources().magic(), 8.0F);
    }

    private static boolean fullSet(ServerPlayer player) {
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            if (!(player.getItemBySlot(slot).getItem() instanceof ArmorItem armor)
                    || armor.getMaterial() != VoidArmor.INSTANCE) return false;
        }
        return true;
    }
}
