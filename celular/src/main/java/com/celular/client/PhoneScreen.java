package com.celular.client;

import com.celular.Celular;
import com.celular.Net;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** La pantalla del celular con todas sus apps. */
public class PhoneScreen extends Screen {
    enum App {
        HOME("Inicio"), MESSAGES("Mensajes"), CALLS("Teléfono"), SOCIAL("MineGram"), CAMERA("Cámara"),
        GALLERY("Galería"), MAPS("Mapa y clima"), CALCULATOR("Calculadora"), NOTES("Notas"), MUSIC("Música"),
        SNAKE("Serpiente"), SETTINGS("Ajustes");

        final String title;

        App(String title) {
            this.title = title;
        }
    }

    private static final int W = 160, H = 232;
    private static final int[] WALLPAPERS = {0xFF1B2A4A, 0xFF3A1B4A, 0xFF12402E, 0xFF4A2A14, 0xFF101010};
    private static SimpleSoundInstance song;

    private App app;
    private int left, top;
    private int page;
    private String chat = "";          // contacto del chat abierto
    private int commenting;            // publicacion que se esta comentando
    private String draft = "";
    private String attachment = "";    // foto de la galeria adjunta
    private String viewing = "";
    // calculadora
    private String shown = "0";
    private double stored;
    private char operator;
    private boolean fresh = true;
    // serpiente
    private final List<int[]> snake = new ArrayList<>();
    private int[] food = {5, 5};
    private int dx = 1, dy, score, ticks;
    private boolean moved, dead;
    private final Random random = new Random();
    private long shownSecond;

    public PhoneScreen() {
        this(ClientState.callState.isEmpty() ? App.HOME : App.CALLS);
    }

    PhoneScreen(App app) {
        super(Component.literal("Celular"));
        this.app = app;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private void go(App next) {
        if (app == App.NOTES) saveNote();
        app = next;
        page = 0;
        chat = "";
        commenting = 0;
        draft = "";
        viewing = "";
        if (next == App.MESSAGES) ClientState.unreadMessages = 0;
        if (next == App.SOCIAL) ClientState.unreadPosts = 0;
        if (next == App.SNAKE) resetSnake();
        rebuildWidgets();
    }

    void refresh(String type) {
        if (type.equals("call") && !ClientState.callState.isEmpty()) app = App.CALLS;
        if (type.equals("photo") || app == App.SNAKE || app == App.CALCULATOR) return;
        // no borrar lo que se esta escribiendo en las notas
        if (app == App.NOTES && !type.equals("note")) return;
        rebuildWidgets();
    }

    private Button button(int x, int y, int w, String label, Runnable action) {
        return addRenderableWidget(Button.builder(Component.literal(label), b -> action.run())
                .bounds(left + x, top + y, w, 16).build());
    }

    private EditBox input(int x, int y, int w, int max, String hint) {
        EditBox box = new EditBox(font, left + x, top + y, w, 14, Component.literal(hint));
        box.setMaxLength(max);
        box.setValue(draft);
        box.setHint(Component.literal(hint));
        box.setResponder(text -> draft = text);
        return addRenderableWidget(box);
    }

    private static CompoundTag tag(String key, String value) {
        CompoundTag tag = new CompoundTag();
        tag.putString(key, value);
        return tag;
    }

    private static CompoundTag id(int value) {
        CompoundTag tag = new CompoundTag();
        tag.putInt("id", value);
        return tag;
    }

    private String nameOf(String uuid) {
        for (Tag t : ClientState.contacts) {
            CompoundTag c = (CompoundTag) t;
            if (c.getString("uuid").equals(uuid)) return c.getString("name");
        }
        return "?";
    }

    /** Numero de telefono fijo de cada jugador. */
    private static String number(String uuid) {
        return String.format("55-%04d-%04d", Math.floorMod(uuid.hashCode(), 10000),
                Math.floorMod(uuid.hashCode() / 10000, 10000));
    }

    private List<CompoundTag> others() {
        List<CompoundTag> list = new ArrayList<>();
        for (Tag t : ClientState.contacts) {
            CompoundTag c = (CompoundTag) t;
            if (!c.getString("uuid").equals(ClientState.me)) list.add(c);
        }
        list.sort((a, b) -> Boolean.compare(b.getBoolean("online"), a.getBoolean("online")));
        return list;
    }

    private void pager(int total, int perPage) {
        int pages = Math.max(1, (total + perPage - 1) / perPage);
        page = Math.min(page, pages - 1);
        if (pages > 1) {
            button(6, 194, 22, "<", () -> { page = Math.max(0, page - 1); rebuildWidgets(); });
            button(132, 194, 22, ">", () -> { page = Math.min(pages - 1, page + 1); rebuildWidgets(); });
        }
    }

    @Override
    protected void init() {
        left = (width - W) / 2;
        top = Math.max(2, (height - H) / 2);
        if (app != App.HOME) button(50, 213, 60, "Inicio", () -> go(App.HOME));

        switch (app) {
            case HOME -> {
                App[] apps = App.values();
                for (int i = 1; i < apps.length; i++) {
                    App target = apps[i];
                    int x = 10 + ((i - 1) % 3) * 50, y = 36 + ((i - 1) / 3) * 46;
                    addRenderableWidget(new IconButton(left + x + 6, top + y, target));
                }
            }
            case MESSAGES -> initMessages();
            case CALLS -> initCalls();
            case SOCIAL -> initSocial();
            case CAMERA -> button(30, 100, 100, "Tomar foto", ClientState::takePhoto);
            case GALLERY -> initGallery();
            case MAPS -> button(20, 190, 120, "Compartir ubicación", () -> {
                BlockPos p = minecraft.player.blockPosition();
                minecraft.player.connection.sendChat("Estoy en X " + p.getX() + " Y " + p.getY() + " Z " + p.getZ());
            });
            case CALCULATOR -> initCalculator();
            case NOTES -> {
                draft = ClientState.note;
                EditBox box = input(8, 34, 144, 400, "Escribe una nota");
                box.setResponder(text -> ClientState.note = text);
                button(40, 190, 80, "Guardar", () -> { saveNote(); ClientState.toast("Notas", "Nota guardada"); });
            }
            case MUSIC -> {
                Object[][] songs = {{"Cat", SoundEvents.MUSIC_DISC_CAT}, {"Blocks", SoundEvents.MUSIC_DISC_BLOCKS},
                        {"Chirp", SoundEvents.MUSIC_DISC_CHIRP}, {"Mellohi", SoundEvents.MUSIC_DISC_MELLOHI},
                        {"Stal", SoundEvents.MUSIC_DISC_STAL}, {"Pigstep", SoundEvents.MUSIC_DISC_PIGSTEP},
                        {"Otherside", SoundEvents.MUSIC_DISC_OTHERSIDE}};
                for (int i = 0; i < songs.length; i++) {
                    SoundEvent sound = (SoundEvent) songs[i][1];
                    button(20, 34 + i * 21, 120, "♪ " + songs[i][0], () -> {
                        stopSong();
                        song = SimpleSoundInstance.forUI(sound, 1.0F, 1.0F);
                        minecraft.getSoundManager().play(song);
                    });
                }
                button(40, 190, 80, "Detener", this::stopSong);
            }
            case SNAKE -> button(108, 194, 46, "Otra", this::resetSnake);
            case SETTINGS -> {
                button(20, 40, 120, "Cambiar fondo", () ->
                        ClientState.wallpaper = (ClientState.wallpaper + 1) % WALLPAPERS.length);
                button(20, 62, 120, ClientState.silent ? "Sonido: apagado" : "Sonido: encendido", () -> {
                    ClientState.silent = !ClientState.silent;
                    rebuildWidgets();
                });
                button(20, 84, 120, "Linterna", () -> Net.toServer("torch", new CompoundTag()));
            }
        }
    }

    private void stopSong() {
        if (song != null) minecraft.getSoundManager().stop(song);
        song = null;
    }

    private void saveNote() {
        Net.toServer("note", tag("text", ClientState.note));
    }

    private void initMessages() {
        if (chat.isEmpty()) {
            List<CompoundTag> list = others();
            pager(list.size(), 7);
            for (int i = page * 7; i < Math.min(list.size(), page * 7 + 7); i++) {
                CompoundTag c = list.get(i);
                button(8, 34 + (i - page * 7) * 22, 144, (c.getBoolean("online") ? "● " : "○ ") + c.getString("name"), () -> {
                    chat = c.getString("uuid");
                    rebuildWidgets();
                });
            }
            return;
        }
        EditBox box = input(8, 177, 144, 120, "Mensaje");
        setInitialFocus(box);
        button(8, 194, 50, "Atrás", () -> { chat = ""; draft = ""; rebuildWidgets(); });
        button(60, 194, 40, attachment.isEmpty() ? "Foto" : "Foto ✔", () -> {
            List<String> photos = Photos.gallery();
            attachment = attachment.isEmpty() && !photos.isEmpty() ? photos.get(0) : "";
            rebuildWidgets();
        });
        button(102, 194, 50, "Enviar", this::sendMessage);
    }

    private void sendMessage() {
        if (draft.isBlank() && attachment.isEmpty()) return;
        CompoundTag out = tag("to", chat);
        out.putString("text", draft);
        byte[] photo = attachment.isEmpty() ? null : Photos.load(attachment);
        if (photo != null) out.putByteArray("photo", photo);
        Net.toServer("message", out);
        draft = "";
        attachment = "";
        rebuildWidgets();
    }

    private void initCalls() {
        String state = ClientState.callState;
        if (state.isEmpty()) {
            List<CompoundTag> list = others().stream().filter(c -> c.getBoolean("online")).toList();
            pager(list.size(), 7);
            for (int i = page * 7; i < Math.min(list.size(), page * 7 + 7); i++) {
                CompoundTag c = list.get(i);
                button(8, 34 + (i - page * 7) * 22, 144, "Llamar a " + c.getString("name"),
                        () -> Net.toServer("call", tag("to", c.getString("uuid"))));
            }
            return;
        }
        if (state.equals("ringing")) button(16, 150, 60, "Contestar", () -> Net.toServer("answer", new CompoundTag()));
        if (state.equals("active")) {
            button(16, 126, 128, Voice.isRecording() ? "Micrófono: ENCENDIDO" : "Activar micrófono", () -> {
                if (Voice.isRecording()) Voice.stopMic();
                else Voice.startMic();
                rebuildWidgets();
            });
        }
        button(state.equals("ringing") ? 84 : 50, 150, 60, state.equals("ringing") ? "Rechazar" : "Colgar",
                () -> Net.toServer("hangup", new CompoundTag()));
    }

    private void initSocial() {
        int total = ClientState.feed.size();
        if (commenting != 0) {
            setInitialFocus(input(8, 177, 144, 60, "Comentario"));
            button(8, 194, 70, "Atrás", () -> { commenting = 0; draft = ""; rebuildWidgets(); });
            button(82, 194, 70, "Comentar", () -> {
                CompoundTag out = id(commenting);
                out.putString("text", draft);
                Net.toServer("comment", out);
                draft = "";
                rebuildWidgets();
            });
            return;
        }
        if (page == -1) { // nueva publicacion
            setInitialFocus(input(8, 130, 144, 120, "¿Qué estás pensando?"));
            button(20, 148, 120, attachment.isEmpty() ? "Añadir última foto" : "Quitar foto", () -> {
                List<String> photos = Photos.gallery();
                attachment = attachment.isEmpty() && !photos.isEmpty() ? photos.get(0) : "";
                rebuildWidgets();
            });
            button(8, 194, 70, "Cancelar", () -> { page = 0; draft = ""; rebuildWidgets(); });
            button(82, 194, 70, "Publicar", () -> {
                CompoundTag out = tag("text", draft);
                byte[] photo = attachment.isEmpty() ? null : Photos.load(attachment);
                if (photo != null) out.putByteArray("photo", photo);
                Net.toServer("post", out);
                draft = "";
                attachment = "";
                page = 0;
                rebuildWidgets();
            });
            return;
        }
        page = Math.min(page, Math.max(0, total - 1));
        button(114, 16, 40, "+ Post", () -> { page = -1; rebuildWidgets(); });
        if (total == 0) return;
        CompoundTag post = post();
        int postId = post.getInt("id");
        boolean liked = post.getList("likes", Tag.TAG_STRING).toString().contains(ClientState.me);
        button(6, 176, 48, (liked ? "♥ " : "♡ ") + post.getList("likes", Tag.TAG_STRING).size(),
                () -> Net.toServer("like", id(postId)));
        button(56, 176, 52, "Comentar", () -> { commenting = postId; draft = ""; rebuildWidgets(); });
        if (post.getString("author").equals(ClientState.me)) {
            button(110, 176, 44, "Borrar", () -> Net.toServer("delete", id(postId)));
        }
        button(6, 194, 70, "< Nuevas", () -> { page = Math.max(0, page - 1); rebuildWidgets(); });
        button(84, 194, 70, "Antiguas >", () -> { page = Math.min(total - 1, page + 1); rebuildWidgets(); });
    }

    /** La publicacion en pantalla; la pagina 0 es la mas nueva. */
    private CompoundTag post() {
        return ClientState.feed.getCompound(ClientState.feed.size() - 1 - page);
    }

    private void initGallery() {
        List<String> photos = Photos.gallery();
        if (!viewing.isEmpty()) {
            button(16, 130, 128, "Publicar en MineGram", () -> {
                String photo = viewing;
                go(App.SOCIAL);
                attachment = photo;
                page = -1;
                rebuildWidgets();
            });
            button(16, 150, 62, "Borrar", () -> { Photos.delete(viewing); viewing = ""; rebuildWidgets(); });
            button(82, 150, 62, "Volver", () -> { viewing = ""; rebuildWidgets(); });
            return;
        }
        pager(photos.size(), 6);
        for (int i = page * 6; i < Math.min(photos.size(), page * 6 + 6); i++) {
            String name = photos.get(i);
            int slot = i - page * 6;
            button(10 + (slot % 2) * 74, 74 + (slot / 2) * 52, 66, "Ver", () -> { viewing = name; rebuildWidgets(); });
        }
    }

    private void initCalculator() {
        String[] keys = {"7", "8", "9", "/", "4", "5", "6", "*", "1", "2", "3", "-", "C", "0", "=", "+"};
        for (int i = 0; i < keys.length; i++) {
            String key = keys[i];
            button(12 + (i % 4) * 35, 70 + (i / 4) * 24, 30, key, () -> press(key.charAt(0)));
        }
    }

    private void press(char key) {
        if (Character.isDigit(key)) {
            shown = fresh || shown.equals("0") ? String.valueOf(key) : shown.length() < 12 ? shown + key : shown;
            fresh = false;
        } else if (key == 'C') {
            shown = "0";
            operator = 0;
            fresh = true;
        } else {
            double value = parse(shown);
            if (operator != 0 && !fresh) {
                value = switch (operator) {
                    case '+' -> stored + value;
                    case '-' -> stored - value;
                    case '*' -> stored * value;
                    default -> stored / value;
                };
                shown = !Double.isFinite(value) ? "Error"
                        : value == Math.rint(value) && Math.abs(value) < 1e12 ? String.valueOf((long) value)
                        : String.format(java.util.Locale.ROOT, "%.6g", value);
            }
            stored = parse(shown);
            operator = key == '=' ? 0 : key;
            fresh = true;
        }
    }

    private static double parse(String text) {
        try {
            return Double.parseDouble(text);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    // ---------- serpiente: tablero de 14 x 14 ----------
    private void resetSnake() {
        snake.clear();
        snake.add(new int[]{3, 7});
        snake.add(new int[]{2, 7});
        dx = 1;
        dy = 0;
        score = 0;
        dead = false;
        food = new int[]{9, 7};
    }

    @Override
    public void tick() {
        super.tick();
        if (app == App.CALLS && ClientState.callState.equals("active")) {
            long second = System.currentTimeMillis() / 1000;
            if (second != shownSecond) shownSecond = second;
        }
        if (app != App.SNAKE || dead || ++ticks % 4 != 0) return;
        int[] head = {snake.get(0)[0] + dx, snake.get(0)[1] + dy};
        moved = false;
        if (head[0] < 0 || head[1] < 0 || head[0] > 13 || head[1] > 13
                || snake.stream().anyMatch(s -> s[0] == head[0] && s[1] == head[1])) {
            dead = true;
            return;
        }
        snake.add(0, head);
        if (head[0] == food[0] && head[1] == food[1]) {
            score++;
            do {
                food = new int[]{random.nextInt(14), random.nextInt(14)};
            } while (snake.stream().anyMatch(s -> s[0] == food[0] && s[1] == food[1]));
        } else {
            snake.remove(snake.size() - 1);
        }
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (app == App.SNAKE && key >= 262 && key <= 265) { // flechas
            if (!moved) {
                if (key == 262 && dx == 0) { dx = 1; dy = 0; }
                else if (key == 263 && dx == 0) { dx = -1; dy = 0; }
                else if (key == 264 && dy == 0) { dx = 0; dy = 1; }
                else if (key == 265 && dy == 0) { dx = 0; dy = -1; }
                moved = true;
            }
            return true;
        }
        if (key == 257 && app == App.MESSAGES && !chat.isEmpty()) { // Enter envia
            sendMessage();
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }

    @Override
    public void removed() {
        if (app == App.NOTES) saveNote();
    }

    // ---------- dibujo ----------
    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        g.fill(left - 5, top - 5, left + W + 5, top + H + 5, 0xFF0A0A0A);
        g.fill(left - 3, top - 3, left + W + 3, top + H + 3, 0xFF2E2E32);
        g.fill(left, top, left + W, top + H, WALLPAPERS[ClientState.wallpaper]);
        g.fill(left, top, left + W, top + 13, 0x80000000);
        g.fill(left + 62, top, left + 98, top + 7, 0xFF0A0A0A); // muesca de la camara
        g.drawString(font, clock(), left + 4, top + 3, 0xFFFFFF, false);
        g.drawString(font, "▂▄▆ █", left + W - 34, top + 3, 0xFFFFFF, false);
        if (app != App.HOME) g.drawString(font, app.title, left + 8, top + 20, 0xFFFFFF);
        content(g);
        super.render(g, mouseX, mouseY, partial);
    }

    private String clock() {
        if (minecraft.level == null) return "--:--";
        long time = (minecraft.level.getDayTime() + 6000) % 24000;
        return String.format("%02d:%02d", time / 1000, time % 1000 * 60 / 1000);
    }

    private void center(GuiGraphics g, String text, int y, int color) {
        g.drawCenteredString(font, text, left + W / 2, top + y, color);
    }

    private int wrapped(GuiGraphics g, String text, int x, int y, int width, int color, int maxLines) {
        List<FormattedCharSequence> lines = font.split(Component.literal(text), width);
        for (int i = 0; i < Math.min(lines.size(), maxLines); i++) {
            g.drawString(font, lines.get(i), left + x, top + y + i * 10, color, false);
        }
        return y + Math.min(lines.size(), maxLines) * 10;
    }

    private void content(GuiGraphics g) {
        switch (app) {
            case HOME -> center(g, minecraft.player == null ? "" : number(ClientState.me), 18, 0xAAAAAA);
            case MESSAGES -> {
                if (chat.isEmpty()) {
                    if (others().isEmpty()) center(g, "No hay contactos todavía", 90, 0xAAAAAA);
                } else {
                    drawChat(g);
                }
            }
            case CALLS -> drawCall(g);
            case SOCIAL -> drawSocial(g);
            case CAMERA -> {
                center(g, "La foto muestra lo que", 60, 0xCCCCCC);
                center(g, "estás mirando", 71, 0xCCCCCC);
            }
            case GALLERY -> {
                List<String> photos = Photos.gallery();
                if (!viewing.isEmpty()) {
                    Photos.drawLocal(g, viewing, left + 8, top + 40, 144);
                } else if (photos.isEmpty()) {
                    center(g, "Aún no tienes fotos", 90, 0xAAAAAA);
                } else {
                    for (int i = page * 6; i < Math.min(photos.size(), page * 6 + 6); i++) {
                        int slot = i - page * 6;
                        Photos.drawLocal(g, photos.get(i), left + 10 + (slot % 2) * 74, top + 36 + (slot / 2) * 52, 66);
                    }
                }
            }
            case MAPS -> drawMap(g);
            case CALCULATOR -> {
                g.fill(left + 12, top + 40, left + 147, top + 62, 0xFF000000);
                g.drawString(font, shown, left + 143 - font.width(shown), top + 47, 0x66FF88, false);
            }
            case SNAKE -> {
                g.fill(left + 10, top + 32, left + 150, top + 172, 0xFF000000);
                g.fill(left + 10 + food[0] * 10, top + 32 + food[1] * 10, left + 19 + food[0] * 10, top + 41 + food[1] * 10, 0xFFE04040);
                for (int[] s : snake) {
                    g.fill(left + 10 + s[0] * 10, top + 32 + s[1] * 10, left + 19 + s[0] * 10, top + 41 + s[1] * 10, 0xFF40D060);
                }
                g.drawString(font, "Puntos: " + score, left + 10, top + 178, 0xFFFFFF);
                g.drawString(font, dead ? "Fin" : "Usa flechas", left + 10, top + 198, 0xAAAAAA);
            }
            default -> { }
        }
    }

    private void drawChat(GuiGraphics g) {
        g.drawString(font, nameOf(chat), left + W - 8 - font.width(nameOf(chat)), top + 20, 0xFFD060);
        int y = 174;
        for (int i = ClientState.messages.size() - 1; i >= 0 && y > 40; i--) {
            CompoundTag m = ClientState.messages.getCompound(i);
            boolean mine = m.getString("from").equals(ClientState.me) && m.getString("to").equals(chat);
            boolean theirs = m.getString("from").equals(chat) && m.getString("to").equals(ClientState.me);
            if (!mine && !theirs) continue;
            int photo = m.getInt("photo");
            List<FormattedCharSequence> lines = font.split(Component.literal(m.getString("text")), 100);
            int h = lines.size() * 10 + (photo != 0 ? 40 : 0) + 5;
            y -= h + 3;
            if (y < 32) break;
            int x = mine ? 46 : 8;
            g.fill(left + x, top + y, left + x + 106, top + y + h, mine ? 0xFF1F7A4C : 0xFF3A3A44);
            for (int n = 0; n < lines.size(); n++) g.drawString(font, lines.get(n), left + x + 3, top + y + 3 + n * 10, 0xFFFFFF, false);
            if (photo != 0) Photos.drawShared(g, photo, left + x + 18, top + y + lines.size() * 10 + 4, 70);
        }
    }

    private void drawCall(GuiGraphics g) {
        String state = ClientState.callState;
        if (state.isEmpty()) {
            if (others().stream().noneMatch(c -> c.getBoolean("online"))) center(g, "Nadie conectado", 90, 0xAAAAAA);
            return;
        }
        center(g, ClientState.callName, 60, 0xFFFFFF);
        long seconds = (System.currentTimeMillis() - ClientState.callStart) / 1000;
        center(g, switch (state) {
            case "calling" -> "Llamando...";
            case "ringing" -> "Llamada entrante";
            default -> String.format("%02d:%02d", seconds / 60, seconds % 60);
        }, 76, 0xAAAAAA);
        if (!Voice.error.isEmpty()) center(g, Voice.error, 100, 0xFF6060);
    }

    private void drawSocial(GuiGraphics g) {
        if (page == -1) {
            if (!attachment.isEmpty()) Photos.drawLocal(g, attachment, left + 24, top + 40, 112);
            return;
        }
        if (ClientState.feed.isEmpty()) {
            center(g, "Sé el primero en publicar", 90, 0xAAAAAA);
            return;
        }
        CompoundTag post = commenting == 0 ? post() : null;
        for (Tag t : ClientState.feed) {
            if (((CompoundTag) t).getInt("id") == commenting) post = (CompoundTag) t;
        }
        if (post == null) return;
        g.drawString(font, "@" + post.getString("name"), left + 8, top + 36, 0xFFD060);
        int y = 48;
        if (post.getInt("photo") != 0) {
            Photos.drawShared(g, post.getInt("photo"), left + 24, top + y, 112);
            y += 66;
        }
        y = wrapped(g, post.getString("text"), 8, y, 144, 0xFFFFFF, 4) + 3;
        var comments = post.getList("comments", Tag.TAG_STRING);
        for (int i = Math.max(0, comments.size() - 6); i < comments.size() && y < 162; i++) {
            y = wrapped(g, comments.getString(i), 8, y, 144, 0xBBBBBB, 2);
        }
    }

    private void drawMap(GuiGraphics g) {
        if (minecraft.level == null || minecraft.player == null) return;
        BlockPos p = minecraft.player.blockPosition();
        String weather = minecraft.level.isThundering() ? "Tormenta" : minecraft.level.isRaining() ? "Lluvia" : "Despejado";
        String biome = minecraft.level.getBiome(p).unwrapKey().map(k -> k.location().getPath().replace('_', ' ')).orElse("?");
        String[] lines = {"X " + p.getX() + "  Y " + p.getY() + "  Z " + p.getZ(),
                "Mirando: " + switch (minecraft.player.getDirection()) {
                    case NORTH -> "norte";
                    case SOUTH -> "sur";
                    case EAST -> "este";
                    default -> "oeste";
                },
                "Clima: " + weather, "Bioma: " + biome, "Día " + minecraft.level.getDayTime() / 24000, "Hora " + clock()};
        for (int i = 0; i < lines.length; i++) g.drawString(font, lines[i], left + 12, top + 40 + i * 16, 0xFFFFFF, false);
    }

    /** Icono de app en la pantalla de inicio. */
    private class IconButton extends Button {
        private final App target;
        private final ResourceLocation icon;

        IconButton(int x, int y, App target) {
            super(x, y, 32, 32, Component.literal(target.title), b -> go(target), DEFAULT_NARRATION);
            this.target = target;
            this.icon = new ResourceLocation(Celular.MODID, "textures/gui/" + target.name().toLowerCase(java.util.Locale.ROOT) + ".png");
        }

        @Override
        protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partial) {
            if (isHoveredOrFocused()) g.fill(getX() - 2, getY() - 2, getX() + 34, getY() + 34, 0x60FFFFFF);
            g.blit(icon, getX(), getY(), 32, 32, 0, 0, 32, 32, 32, 32);
            String name = target == App.MAPS ? "Mapa" : target == App.CALCULATOR ? "Calc." : target.title;
            g.pose().pushPose();
            g.pose().translate(getX() + 16, getY() + 35, 0);
            g.pose().scale(0.75F, 0.75F, 1.0F);
            g.drawCenteredString(font, name, 0, 0, 0xFFFFFF);
            g.pose().popPose();
            int unread = target == App.MESSAGES ? ClientState.unreadMessages : target == App.SOCIAL ? ClientState.unreadPosts : 0;
            if (unread > 0) {
                g.fill(getX() + 24, getY() - 3, getX() + 35, getY() + 7, 0xFFE03030);
                g.drawCenteredString(font, String.valueOf(Math.min(unread, 9)), getX() + 30, getY() - 2, 0xFFFFFF);
            }
        }
    }
}
