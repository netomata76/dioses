package com.devorador;

import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Quien cae al vacio del Abismo vuelve a la arena, herido, sin perder sus cosas. */
@Mod.EventBusSubscriber(modid = Devorador.MODID)
public class Events {
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        if (player.level().dimension() != Devorador.ABISMO || player.getY() > Arena.Y - 30 || player.isSpectator()) return;
        player.teleportTo(0.5D, Arena.Y + 2, 26.5D);
        player.resetFallDistance();
        player.hurt(player.damageSources().magic(), 8.0F);
    }
}
