package com.celular;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** El "operador telefonico": valida todo lo que pide cada jugador. */
@Mod.EventBusSubscriber(modid = Celular.MODID)
public final class ServerLogic {
    public static final int PHOTO_BYTES = 112 * 63 * 2;
    private static final int MAX_MESSAGES = 600, MAX_POSTS = 60;

    /** Una llamada: quien marca, a quien y si ya contestaron. */
    private static final class Call {
        final UUID from, to;
        boolean active;

        Call(UUID from, UUID to) {
            this.from = from;
            this.to = to;
        }

        UUID other(UUID me) {
            return me.equals(from) ? to : from;
        }
    }

    private static final Map<UUID, Call> CALLS = new HashMap<>();
    private static final Map<String, Long> LAST = new HashMap<>();

    private ServerLogic() {}

    private static boolean hasPhone(ServerPlayer player) {
        return player.getInventory().countItem(Celular.PHONE.get()) > 0;
    }

    public static void handle(ServerPlayer player, String type, CompoundTag in) {
        if (!hasPhone(player)) return;
        MinecraftServer server = player.server;
        PhoneData data = PhoneData.get(server);
        String me = player.getUUID().toString();
        register(data, player);

        switch (type) {
            case "open" -> {
                sendContacts(player, data);
                sendMessages(player, data);
                sendFeed(player, data);
                CompoundTag note = new CompoundTag();
                note.putString("text", data.map("notas").getString(me));
                Net.toPlayer(player, "note", note);
                sendCall(player);
            }
            case "message" -> {
                String to = in.getString("to");
                String text = clean(in.getString("text"), 120);
                int photo = in.contains("photo") ? storePhoto(data, in.getByteArray("photo")) : 0;
                if (!data.map("usuarios").contains(to) || (text.isEmpty() && photo == 0) || tooFast(me + "m", 500)) return;
                CompoundTag message = new CompoundTag();
                message.putString("from", me);
                message.putString("to", to);
                message.putString("text", text);
                message.putInt("photo", photo);
                ListTag messages = data.list("mensajes");
                messages.add(message);
                while (messages.size() > MAX_MESSAGES) removePhoto(data, ((CompoundTag) messages.remove(0)).getInt("photo"));
                sendMessages(player, data);
                ServerPlayer target = find(server, to);
                if (target != null && target != player && hasPhone(target)) {
                    sendMessages(target, data);
                    notify(target, "msg", player.getGameProfile().getName(), text.isEmpty() ? "[Foto]" : text);
                }
            }
            case "post" -> {
                String text = clean(in.getString("text"), 120);
                int photo = in.contains("photo") ? storePhoto(data, in.getByteArray("photo")) : 0;
                if ((text.isEmpty() && photo == 0) || tooFast(me + "p", 3000)) return;
                CompoundTag post = new CompoundTag();
                post.putInt("id", data.nextId());
                post.putString("author", me);
                post.putString("name", player.getGameProfile().getName());
                post.putString("text", text);
                post.putInt("photo", photo);
                ListTag posts = data.list("posts");
                posts.add(post);
                while (posts.size() > MAX_POSTS) removePhoto(data, ((CompoundTag) posts.remove(0)).getInt("photo"));
                broadcastFeed(server, data);
                for (ServerPlayer other : server.getPlayerList().getPlayers()) {
                    if (other != player && hasPhone(other)) {
                        notify(other, "post", player.getGameProfile().getName(), "Publicó en MineGram");
                    }
                }
            }
            case "like", "comment", "delete" -> {
                ListTag posts = data.list("posts");
                for (int i = 0; i < posts.size(); i++) {
                    CompoundTag post = posts.getCompound(i);
                    if (post.getInt("id") != in.getInt("id")) continue;
                    if (type.equals("like")) {
                        ListTag likes = post.getList("likes", Tag.TAG_STRING);
                        if (!likes.remove(StringTag.valueOf(me))) likes.add(StringTag.valueOf(me));
                        post.put("likes", likes);
                    } else if (type.equals("comment")) {
                        String text = clean(in.getString("text"), 60);
                        if (text.isEmpty() || tooFast(me + "c", 1000)) return;
                        ListTag comments = post.getList("comments", Tag.TAG_STRING);
                        comments.add(StringTag.valueOf(player.getGameProfile().getName() + ": " + text));
                        while (comments.size() > 20) comments.remove(0);
                        post.put("comments", comments);
                    } else if (post.getString("author").equals(me)) {
                        removePhoto(data, post.getInt("photo"));
                        posts.remove(i);
                    } else {
                        return;
                    }
                    broadcastFeed(server, data);
                    break;
                }
            }
            case "photo" -> {
                int id = in.getInt("id");
                byte[] pixels = data.map("fotos").getByteArray(String.valueOf(id));
                if (pixels.length != PHOTO_BYTES) return;
                CompoundTag out = new CompoundTag();
                out.putInt("id", id);
                out.putByteArray("pixels", pixels);
                Net.toPlayer(player, "photo", out);
            }
            case "note" -> data.map("notas").putString(me, clean(in.getString("text"), 400));
            case "torch" -> {
                if (player.hasEffect(MobEffects.NIGHT_VISION)) player.removeEffect(MobEffects.NIGHT_VISION);
                else player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 20 * 120, 0, true, false));
            }
            case "call" -> call(player, in.getString("to"));
            case "answer" -> {
                Call call = CALLS.get(player.getUUID());
                if (call == null || call.active || !call.to.equals(player.getUUID())) return;
                call.active = true;
                sendCall(player);
                ServerPlayer caller = server.getPlayerList().getPlayer(call.from);
                if (caller != null) sendCall(caller);
            }
            case "hangup" -> hangUp(server, player.getUUID());
            default -> { }
        }
        data.setDirty();
    }

    private static void register(PhoneData data, ServerPlayer player) {
        data.map("usuarios").putString(player.getUUID().toString(), player.getGameProfile().getName());
    }

    private static String clean(String text, int max) {
        String out = text.replace('§', ' ').strip();
        return out.length() > max ? out.substring(0, max) : out;
    }

    private static boolean tooFast(String key, long millis) {
        long now = System.currentTimeMillis();
        if (now - LAST.getOrDefault(key, 0L) < millis) return true;
        LAST.put(key, now);
        return false;
    }

    private static int storePhoto(PhoneData data, byte[] pixels) {
        if (pixels.length != PHOTO_BYTES) return 0;
        int id = data.nextId();
        data.map("fotos").putByteArray(String.valueOf(id), pixels);
        return id;
    }

    private static void removePhoto(PhoneData data, int id) {
        if (id != 0) data.map("fotos").remove(String.valueOf(id));
    }

    private static ServerPlayer find(MinecraftServer server, String uuid) {
        try {
            return server.getPlayerList().getPlayer(UUID.fromString(uuid));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private static void sendContacts(ServerPlayer player, PhoneData data) {
        CompoundTag users = data.map("usuarios");
        ListTag list = new ListTag();
        // los jugadores conectados aparecen aunque todavia no hayan usado su celular
        for (ServerPlayer online : player.server.getPlayerList().getPlayers()) register(data, online);
        for (String uuid : users.getAllKeys()) {
            CompoundTag contact = new CompoundTag();
            contact.putString("uuid", uuid);
            contact.putString("name", users.getString(uuid));
            contact.putBoolean("online", find(player.server, uuid) != null);
            list.add(contact);
        }
        CompoundTag out = new CompoundTag();
        out.put("list", list);
        out.putString("me", player.getUUID().toString());
        Net.toPlayer(player, "contacts", out);
    }

    /** Cada jugador recibe solo sus propias conversaciones (las ultimas 150). */
    private static void sendMessages(ServerPlayer player, PhoneData data) {
        String me = player.getUUID().toString();
        ListTag all = data.list("mensajes");
        ListTag mine = new ListTag();
        for (int i = all.size() - 1; i >= 0 && mine.size() < 150; i--) {
            CompoundTag m = all.getCompound(i);
            if (m.getString("from").equals(me) || m.getString("to").equals(me)) mine.add(0, m.copy());
        }
        CompoundTag out = new CompoundTag();
        out.put("list", mine);
        Net.toPlayer(player, "messages", out);
    }

    private static void sendFeed(ServerPlayer player, PhoneData data) {
        CompoundTag out = new CompoundTag();
        out.put("list", data.list("posts").copy());
        Net.toPlayer(player, "feed", out);
    }

    private static void broadcastFeed(MinecraftServer server, PhoneData data) {
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            if (hasPhone(p)) sendFeed(p, data);
        }
    }

    private static void notify(ServerPlayer player, String kind, String from, String text) {
        CompoundTag out = new CompoundTag();
        out.putString("kind", kind);
        out.putString("from", from);
        out.putString("text", text);
        Net.toPlayer(player, "notify", out);
    }

    // ---------- llamadas ----------
    private static void call(ServerPlayer player, String uuid) {
        ServerPlayer target = find(player.server, uuid);
        String error = null;
        if (target == null || target == player || !hasPhone(target)) error = "No disponible";
        else if (CALLS.containsKey(target.getUUID())) error = "Línea ocupada";
        if (error != null || CALLS.containsKey(player.getUUID())) {
            notify(player, "info", "Llamada", error == null ? "Ya estás en una llamada" : error);
            return;
        }
        Call call = new Call(player.getUUID(), target.getUUID());
        CALLS.put(call.from, call);
        CALLS.put(call.to, call);
        sendCall(player);
        sendCall(target);
        notify(target, "call", player.getGameProfile().getName(), "Llamada entrante: abre tu celular");
    }

    private static void sendCall(ServerPlayer player) {
        Call call = CALLS.get(player.getUUID());
        CompoundTag out = new CompoundTag();
        if (call != null) {
            UUID other = call.other(player.getUUID());
            ServerPlayer peer = player.server.getPlayerList().getPlayer(other);
            out.putString("state", call.active ? "active" : call.from.equals(player.getUUID()) ? "calling" : "ringing");
            out.putString("name", peer == null ? "?" : peer.getGameProfile().getName());
        }
        Net.toPlayer(player, "call", out);
    }

    private static void hangUp(MinecraftServer server, UUID who) {
        Call call = CALLS.remove(who);
        if (call == null) return;
        CALLS.remove(call.other(who));
        for (UUID id : new UUID[]{call.from, call.to}) {
            ServerPlayer p = server.getPlayerList().getPlayer(id);
            if (p != null) Net.toPlayer(p, "call", new CompoundTag());
        }
    }

    /** La voz solo pasa entre los dos jugadores de una llamada contestada. */
    public static void audio(ServerPlayer player, byte[] sound) {
        Call call = CALLS.get(player.getUUID());
        if (call == null || !call.active) return;
        ServerPlayer peer = player.server.getPlayerList().getPlayer(call.other(player.getUUID()));
        if (peer != null) Net.toPlayer(peer, sound);
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) hangUp(player.server, player.getUUID());
    }

    @SubscribeEvent
    public static void onStop(ServerStoppedEvent event) {
        CALLS.clear();
        LAST.clear();
    }
}
