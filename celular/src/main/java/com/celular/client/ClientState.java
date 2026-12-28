package com.celular.client;

import com.celular.Celular;
import com.celular.Net;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Lo que el celular sabe en la computadora del jugador. */
@Mod.EventBusSubscriber(modid = Celular.MODID, value = Dist.CLIENT)
public final class ClientState {
    static ListTag contacts = new ListTag();
    static ListTag messages = new ListTag();
    static ListTag feed = new ListTag();
    static String me = "";
    static String note = "";
    static String callState = "";
    static String callName = "";
    static long callStart;
    static int unreadMessages, unreadPosts;
    static boolean silent;
    static int wallpaper;

    private static int photoDelay;
    private static boolean hudWasHidden;
    private static int ticks;

    private ClientState() {}

    public static void open() {
        Net.toServer("open", new CompoundTag());
        Minecraft.getInstance().setScreen(new PhoneScreen());
    }

    public static void receive(String type, CompoundTag data) {
        switch (type) {
            case "contacts" -> {
                contacts = data.getList("list", Tag.TAG_COMPOUND);
                me = data.getString("me");
            }
            case "messages" -> messages = data.getList("list", Tag.TAG_COMPOUND);
            case "feed" -> feed = data.getList("list", Tag.TAG_COMPOUND);
            case "note" -> note = data.getString("text");
            case "photo" -> Photos.received(data.getInt("id"), data.getByteArray("pixels"));
            case "call" -> call(data);
            case "notify" -> {
                String kind = data.getString("kind");
                if (kind.equals("msg")) unreadMessages++;
                if (kind.equals("post")) unreadPosts++;
                toast(data.getString("from"), data.getString("text"));
                if (!silent) sound(SoundEvents.NOTE_BLOCK_CHIME.value(), 1.4F);
            }
            default -> { }
        }
        if (Minecraft.getInstance().screen instanceof PhoneScreen screen) screen.refresh(type);
    }

    private static void call(CompoundTag data) {
        String before = callState;
        callState = data.getString("state");
        callName = data.getString("name");
        if (callState.equals("active") && !before.equals("active")) callStart = System.currentTimeMillis();
        if (callState.isEmpty()) Voice.stop();
    }

    static void toast(String title, String text) {
        SystemToast.addOrUpdate(Minecraft.getInstance().getToasts(), SystemToast.SystemToastIds.PERIODIC_NOTIFICATION,
                Component.literal(title), Component.literal(text));
    }

    static void sound(net.minecraft.sounds.SoundEvent event, float pitch) {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(event, pitch, 0.8F));
    }

    /** Cierra el celular, oculta la interfaz y toma la foto unos instantes despues. */
    static void takePhoto() {
        Minecraft mc = Minecraft.getInstance();
        hudWasHidden = mc.options.hideGui;
        mc.options.hideGui = true;
        mc.setScreen(null);
        photoDelay = 10;
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        ticks++;
        if (!silent && callState.equals("ringing") && ticks % 30 == 0) sound(SoundEvents.NOTE_BLOCK_BELL.value(), 1.0F);
    }

    @SubscribeEvent
    public static void onRender(TickEvent.RenderTickEvent event) {
        if (event.phase != TickEvent.Phase.END || photoDelay == 0 || --photoDelay > 0) return;
        Minecraft mc = Minecraft.getInstance();
        Photos.capture();
        mc.options.hideGui = hudWasHidden;
        sound(SoundEvents.NOTE_BLOCK_HAT.value(), 2.0F);
        mc.setScreen(new PhoneScreen(PhoneScreen.App.GALLERY));
    }

    /** Aviso en pantalla mientras hay una llamada con el celular cerrado. */
    @SubscribeEvent
    public static void onHud(RenderGuiEvent.Post event) {
        if (!callState.equals("active") || Minecraft.getInstance().screen instanceof PhoneScreen) return;
        String text = "En llamada con " + callName + (Voice.isRecording() ? "  ● micrófono encendido" : "");
        event.getGuiGraphics().drawString(Minecraft.getInstance().font, text, 6, 6,
                Voice.isRecording() ? 0xFF5050 : 0x60FF80);
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        contacts = new ListTag();
        messages = new ListTag();
        feed = new ListTag();
        note = "";
        callState = "";
        unreadMessages = unreadPosts = 0;
        Voice.stop();
        Photos.forget();
    }
}
