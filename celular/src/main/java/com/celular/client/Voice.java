package com.celular.client;

import com.celular.Net;
import net.minecraft.client.Minecraft;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;
import javax.sound.sampled.TargetDataLine;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

/** Voz en las llamadas. El microfono solo se abre si el jugador lo activa. */
public final class Voice {
    private static final AudioFormat FORMAT = new AudioFormat(16000.0F, 16, 1, true, false);
    private static final int SAMPLES = 800; // 50 ms

    private static final BlockingQueue<byte[]> INCOMING = new ArrayBlockingQueue<>(10);
    private static volatile boolean recording;
    private static volatile boolean listening;
    public static volatile String error = "";

    private Voice() {}

    public static boolean isRecording() {
        return recording;
    }

    public static synchronized void startMic() {
        if (recording) return;
        recording = true;
        error = "";
        Thread thread = new Thread(() -> {
            try (TargetDataLine mic = AudioSystem.getTargetDataLine(FORMAT)) {
                mic.open(FORMAT, SAMPLES * 8);
                mic.start();
                byte[] pcm = new byte[SAMPLES * 2];
                while (recording) {
                    int read = mic.read(pcm, 0, pcm.length);
                    byte[] packed = new byte[read / 2];
                    for (int i = 0; i < packed.length; i++) {
                        packed[i] = encode((short) ((pcm[i * 2] & 0xFF) | (pcm[i * 2 + 1] << 8)));
                    }
                    Minecraft.getInstance().execute(() -> {
                        if (recording && Minecraft.getInstance().getConnection() != null) Net.toServer(packed);
                    });
                }
            } catch (Exception e) {
                error = "No se pudo usar el micrófono";
                recording = false;
            }
        }, "celular-microfono");
        thread.setDaemon(true);
        thread.start();
    }

    public static void play(byte[] sound) {
        if (!"active".equals(ClientState.callState)) return;
        if (!INCOMING.offer(sound)) {
            INCOMING.poll();
            INCOMING.offer(sound);
        }
        startSpeaker();
    }

    private static synchronized void startSpeaker() {
        if (listening) return;
        listening = true;
        Thread thread = new Thread(() -> {
            try (SourceDataLine speaker = AudioSystem.getSourceDataLine(FORMAT)) {
                speaker.open(FORMAT, SAMPLES * 8);
                speaker.start();
                while (listening) {
                    byte[] packed = INCOMING.poll(200, TimeUnit.MILLISECONDS);
                    if (packed == null) continue;
                    byte[] pcm = new byte[packed.length * 2];
                    for (int i = 0; i < packed.length; i++) {
                        short s = decode(packed[i]);
                        pcm[i * 2] = (byte) s;
                        pcm[i * 2 + 1] = (byte) (s >> 8);
                    }
                    speaker.write(pcm, 0, pcm.length);
                }
            } catch (Exception e) {
                error = "No se pudo reproducir la voz";
            }
            listening = false;
        }, "celular-altavoz");
        thread.setDaemon(true);
        thread.start();
    }

    public static void stop() {
        recording = false;
        listening = false;
        INCOMING.clear();
    }

    public static void stopMic() {
        recording = false;
    }

    // compresion mu-law: 1 byte por muestra
    private static byte encode(short sample) {
        int sign = sample < 0 ? 0x80 : 0;
        int value = Math.min(Math.abs((int) sample), 32635) + 132;
        int exponent = 31 - Integer.numberOfLeadingZeros(value) - 7;
        int mantissa = (value >> (exponent + 3)) & 0x0F;
        return (byte) ~(sign | (exponent << 4) | mantissa);
    }

    private static short decode(byte coded) {
        int u = ~coded & 0xFF;
        int value = (((u & 0x0F) << 3) + 132) << ((u & 0x70) >> 4);
        return (short) ((u & 0x80) != 0 ? 132 - value : value - 132);
    }
}
