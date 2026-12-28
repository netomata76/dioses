package com.celular;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.function.Supplier;

/** Red: un paquete de datos en cada sentido y uno de audio. */
public final class Net {
    public static final int MAX_AUDIO = 1600;
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(Celular.MODID, "red"), () -> "1", "1"::equals, "1"::equals);

    private Net() {}

    public record Action(String type, CompoundTag data) {}
    public record Update(String type, CompoundTag data) {}
    public record AudioUp(byte[] sound) {}
    public record AudioDown(byte[] sound) {}

    public static void register() {
        CHANNEL.registerMessage(0, Action.class,
                (m, b) -> { b.writeUtf(m.type, 32); b.writeNbt(m.data); },
                b -> new Action(b.readUtf(32), tag(b)),
                (m, ctx) -> server(ctx, p -> ServerLogic.handle(p, m.type, m.data)));
        CHANNEL.registerMessage(1, Update.class,
                (m, b) -> { b.writeUtf(m.type, 32); b.writeNbt(m.data); },
                b -> new Update(b.readUtf(32), tag(b)),
                (m, ctx) -> client(ctx, () -> com.celular.client.ClientState.receive(m.type, m.data)));
        CHANNEL.registerMessage(2, AudioUp.class,
                (m, b) -> b.writeByteArray(m.sound),
                b -> new AudioUp(b.readByteArray(MAX_AUDIO)),
                (m, ctx) -> server(ctx, p -> ServerLogic.audio(p, m.sound)));
        CHANNEL.registerMessage(3, AudioDown.class,
                (m, b) -> b.writeByteArray(m.sound),
                b -> new AudioDown(b.readByteArray(MAX_AUDIO)),
                (m, ctx) -> client(ctx, () -> com.celular.client.Voice.play(m.sound)));
    }

    private static CompoundTag tag(FriendlyByteBuf buf) {
        CompoundTag tag = buf.readNbt();
        return tag == null ? new CompoundTag() : tag;
    }

    private static void server(Supplier<NetworkEvent.Context> ctx, java.util.function.Consumer<ServerPlayer> run) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player != null) run.accept(player);
        });
        ctx.get().setPacketHandled(true);
    }

    private static void client(Supplier<NetworkEvent.Context> ctx, Runnable run) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> run.run()));
        ctx.get().setPacketHandled(true);
    }

    public static void toServer(String type, CompoundTag data) {
        CHANNEL.sendToServer(new Action(type, data));
    }

    public static void toServer(byte[] sound) {
        CHANNEL.sendToServer(new AudioUp(sound));
    }

    public static void toPlayer(ServerPlayer player, String type, CompoundTag data) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new Update(type, data));
    }

    public static void toPlayer(ServerPlayer player, byte[] sound) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new AudioDown(sound));
    }
}
