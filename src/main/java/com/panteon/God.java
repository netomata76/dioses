package com.panteon;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/** Datos de cada dios. Para balancear la pelea, cambia vida y dano aqui. */
public enum God {
    TLALOC("tlaloc", 300, 8, 0x1E88A8, 0x7FE7E0),
    HUITZILOPOCHTLI("huitzilopochtli", 350, 11, 0x1C5FB0, 0xF2B21B),
    KUKULKAN("kukulkan", 320, 9, 0x2E8B3A, 0xE8D44D),
    AH_PUCH("ah_puch", 400, 10, 0x2B2B2B, 0xD9D2BD),
    THOR("thor", 380, 12, 0x8E3A20, 0x9AA0A8),
    ODIN("odin", 450, 11, 0x2E3A64, 0xC8C8C4),
    LOKI("loki", 320, 8, 0x24603E, 0xECB828),
    HEL("hel", 400, 10, 0x34426A, 0xE0BEAA);

    public final String id;
    public final double health;
    public final double damage;
    public final int color1;
    public final int color2;

    God(String id, double health, double damage, int color1, int color2) {
        this.id = id;
        this.health = health;
        this.damage = damage;
        this.color1 = color1;
        this.color2 = color2;
    }

    /** Nombre del encantamiento exclusivo de su arma. */
    public String enchantId() {
        return switch (this) {
            case TLALOC -> "tormenta_eterna";
            case HUITZILOPOCHTLI -> "sol_ardiente";
            case KUKULKAN -> "aliento_del_viento";
            case AH_PUCH -> "devorador_de_almas";
            case THOR -> "fuerza_del_trueno";
            case ODIN -> "sabiduria_runica";
            case LOKI -> "engano";
            case HEL -> "aliento_de_helheim";
        };
    }

    /** Ofrenda que pide el altar. */
    public Item offering() {
        return switch (this) {
            case TLALOC -> Items.LILY_PAD;
            case HUITZILOPOCHTLI -> Items.FEATHER;
            case KUKULKAN -> Items.GOLD_INGOT;
            case AH_PUCH -> Items.BONE;
            case THOR -> Items.IRON_INGOT;
            case ODIN -> Items.INK_SAC;
            case LOKI -> Items.APPLE;
            case HEL -> Items.SNOWBALL;
        };
    }
}
