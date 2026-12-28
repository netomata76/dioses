package com.celular.client;

import com.celular.Net;
import com.celular.ServerLogic;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Fotos de 112 x 63 en color de 16 bits, tomadas de la pantalla del juego. */
public final class Photos {
    public static final int W = 112, H = 63;
    private static final int MAX_GALLERY = 30;

    private static final Map<String, ResourceLocation> TEXTURES = new HashMap<>();
    private static final Map<Integer, byte[]> RECEIVED = new HashMap<>();
    private static final Set<Integer> ASKED = new HashSet<>();

    private Photos() {}

    private static Path folder() {
        return Minecraft.getInstance().gameDirectory.toPath().resolve("celular_fotos");
    }

    /** Las fotos de tu galeria, de la mas nueva a la mas antigua. */
    public static List<String> gallery() {
        List<String> names = new ArrayList<>();
        try (var files = Files.list(folder())) {
            files.map(p -> p.getFileName().toString()).filter(n -> n.endsWith(".foto"))
                    .sorted(java.util.Comparator.reverseOrder()).limit(MAX_GALLERY).forEach(names::add);
        } catch (IOException ignored) {
            // todavia no hay fotos
        }
        return names;
    }

    public static byte[] load(String name) {
        try {
            byte[] pixels = Files.readAllBytes(folder().resolve(name));
            return pixels.length == ServerLogic.PHOTO_BYTES ? pixels : null;
        } catch (IOException e) {
            return null;
        }
    }

    public static void delete(String name) {
        try {
            Files.deleteIfExists(folder().resolve(name));
        } catch (IOException ignored) {
            // se queda en la galeria
        }
    }

    public static void capture() {
        try (NativeImage screen = Screenshot.takeScreenshot(Minecraft.getInstance().getMainRenderTarget())) {
            byte[] out = new byte[ServerLogic.PHOTO_BYTES];
            // recorta al centro en formato 16:9
            int cw = Math.min(screen.getWidth(), screen.getHeight() * W / H);
            int ch = cw * H / W;
            int x0 = (screen.getWidth() - cw) / 2, y0 = (screen.getHeight() - ch) / 2;
            for (int y = 0; y < H; y++) {
                for (int x = 0; x < W; x++) {
                    int abgr = screen.getPixelRGBA(x0 + x * cw / W, y0 + y * ch / H);
                    int r = abgr & 0xFF, g = (abgr >> 8) & 0xFF, b = (abgr >> 16) & 0xFF;
                    int c = ((r >> 3) << 11) | ((g >> 2) << 5) | (b >> 3);
                    out[(y * W + x) * 2] = (byte) (c >> 8);
                    out[(y * W + x) * 2 + 1] = (byte) c;
                }
            }
            Files.createDirectories(folder());
            Files.write(folder().resolve(System.currentTimeMillis() + ".foto"), out);
        } catch (IOException e) {
            ClientState.toast("Cámara", "No se pudo guardar la foto");
        }
    }

    private static ResourceLocation texture(String key, byte[] pixels) {
        return TEXTURES.computeIfAbsent(key, k -> {
            NativeImage image = new NativeImage(W, H, false);
            for (int i = 0; i < W * H; i++) {
                int c = ((pixels[i * 2] & 0xFF) << 8) | (pixels[i * 2 + 1] & 0xFF);
                int r = ((c >> 11) & 31) * 255 / 31, g = ((c >> 5) & 63) * 255 / 63, b = (c & 31) * 255 / 31;
                image.setPixelRGBA(i % W, i / W, 0xFF000000 | (b << 16) | (g << 8) | r);
            }
            return Minecraft.getInstance().getTextureManager().register("celular_foto", new DynamicTexture(image));
        });
    }

    public static void drawLocal(GuiGraphics g, String name, int x, int y, int width) {
        ResourceLocation cached = TEXTURES.get(name);
        if (cached == null) {
            byte[] pixels = load(name);
            if (pixels == null) return;
            cached = texture(name, pixels);
        }
        draw(g, cached, x, y, width);
    }

    /** Foto guardada en el servidor; la pide una sola vez. */
    public static void drawShared(GuiGraphics g, int id, int x, int y, int width) {
        byte[] pixels = RECEIVED.get(id);
        if (pixels != null) {
            draw(g, texture("servidor" + id, pixels), x, y, width);
            return;
        }
        g.fill(x, y, x + width, y + width * H / W, 0xFF444444);
        if (ASKED.add(id)) {
            CompoundTag tag = new CompoundTag();
            tag.putInt("id", id);
            Net.toServer("photo", tag);
        }
    }

    private static void draw(GuiGraphics g, ResourceLocation texture, int x, int y, int width) {
        g.blit(texture, x, y, width, width * H / W, 0, 0, W, H, W, H);
    }

    public static void received(int id, byte[] pixels) {
        if (pixels.length == ServerLogic.PHOTO_BYTES) RECEIVED.put(id, pixels);
    }

    /** Al salir del mundo se olvidan las fotos del servidor. */
    public static void forget() {
        var manager = Minecraft.getInstance().getTextureManager();
        TEXTURES.values().forEach(manager::release);
        TEXTURES.clear();
        RECEIVED.clear();
        ASKED.clear();
    }
}
