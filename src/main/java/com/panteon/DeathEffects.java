package com.panteon;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.block.Blocks;

/** Particulas y sonidos de la muerte de cada dios. */
public final class DeathEffects {
    private DeathEffects() {}

    public static void tick(ServerLevel level, GodBoss boss, God god, int time) {
        float p = time / (float) GodBoss.DEATH_TICKS;
        double x = boss.getX(), y = boss.getY(), z = boss.getZ();
        double angle = time * 0.35D;
        switch (god) {
            case TLALOC -> { // regresa al agua: lluvia, rayos y un remolino
                if (time == 1) sound(level, boss, SoundEvents.LIGHTNING_BOLT_THUNDER, 0.6F);
                particles(level, ParticleTypes.RAIN, x, y + 5, z, 40, 2.5, 0.3);
                particles(level, ParticleTypes.FALLING_WATER, x, y + 3, z, 15, 1.0, 1.0);
                ring(level, ParticleTypes.SPLASH, x, y + 0.2, z, 1.0 + p * 3, angle, 8);
                if (time % 20 == 10) {
                    bolt(level, x + Math.cos(angle) * 3, y, z + Math.sin(angle) * 3);
                    sound(level, boss, SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 0.8F);
                }
            }
            case HUITZILOPOCHTLI -> { // asciende y se convierte en el sol
                if (time == 1) sound(level, boss, SoundEvents.BLAZE_DEATH, 0.5F);
                double h = y + 1.5 + p * p * 3.5;
                ring(level, ParticleTypes.FLAME, x, h, z, 2.5 - p * 1.5, angle, 6);
                ring(level, ParticleTypes.FLAME, x, h - 1, z, 1.5, -angle, 4);
                particles(level, ParticleTypes.LAVA, x, y + 0.5, z, 3, 0.8, 0.2);
                if (time % 25 == 0) sound(level, boss, SoundEvents.BLAZE_SHOOT, 0.6F + p);
            }
            case KUKULKAN -> { // sube en espiral y se vuelve la estrella de la manana
                if (time == 1) sound(level, boss, SoundEvents.ENDER_DRAGON_GROWL, 1.2F);
                double h = y + p * 6;
                ring(level, ParticleTypes.HAPPY_VILLAGER, x, h, z, 2.0, angle, 3);
                ring(level, ParticleTypes.CLOUD, x, h - 0.8, z, 1.5, angle + 1.5, 3);
                ring(level, ParticleTypes.END_ROD, x, h + 0.8, z, 1.0, -angle, 2);
                if (time % 15 == 0) sound(level, boss, SoundEvents.ENDER_DRAGON_FLAP, 0.8F + p);
            }
            case AH_PUCH -> { // se desmorona y Xibalba se lo traga
                if (time == 1) sound(level, boss, SoundEvents.WITHER_DEATH, 0.7F);
                ParticleOptions bones = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BONE_BLOCK.defaultBlockState());
                particles(level, bones, x, y + 2.5 * (1 - p), z, 12, 0.6, 0.6);
                particles(level, ParticleTypes.SOUL, x, y + 0.5, z, 3, 1.2, 0.4);
                ring(level, ParticleTypes.SOUL_FIRE_FLAME, x, y + 0.1, z, 2.5, angle, 10);
                particles(level, ParticleTypes.LARGE_SMOKE, x, y + 0.2, z, 6, 1.0, 0.1);
                if (time % 12 == 0) sound(level, boss, SoundEvents.BONE_BLOCK_BREAK, 0.6F);
            }
            case THOR -> { // da nueve pasos hacia atras y cae, como en el Ragnarok
                if (time == 1) sound(level, boss, SoundEvents.LIGHTNING_BOLT_THUNDER, 0.5F);
                particles(level, ParticleTypes.ELECTRIC_SPARK, x, y + 2, z, 20, 1.2, 1.5);
                if (time % 8 == 0 && time <= 72) sound(level, boss, SoundEvents.ANVIL_LAND, 0.5F);
                if (time % 25 == 0) bolt(level, x + Math.cos(angle) * 3, y, z + Math.sin(angle) * 3);
            }
            case ODIN -> { // Fenrir lo devora: un torbellino de sombras y cuervos
                if (time == 1) sound(level, boss, SoundEvents.WOLF_HOWL, 0.5F);
                ring(level, ParticleTypes.SQUID_INK, x, y + 0.3 + p * 3, z, 3.5 - p * 3, angle, 8);
                ring(level, ParticleTypes.LARGE_SMOKE, x, y + 1.5, z, 3.0 - p * 2.5, -angle, 6);
                if (time % 20 == 0) sound(level, boss, SoundEvents.PARROT_FLY, 0.6F);
            }
            case LOKI -> { // parpadea entre ilusiones
                if (time == 1) sound(level, boss, SoundEvents.WITCH_CELEBRATE, 0.8F);
                ring(level, ParticleTypes.WITCH, x, y + 1.5, z, 1.8, angle, 6);
                if (time % 10 == 0) {
                    particles(level, ParticleTypes.POOF, x + Math.cos(time) * 3, y + 1, z + Math.sin(time) * 3, 25, 0.4, 0.8);
                    sound(level, boss, SoundEvents.ILLUSIONER_MIRROR_MOVE, 0.8F + p);
                }
            }
            case HEL -> { // se congela y se hace pedazos
                if (time == 1) sound(level, boss, SoundEvents.GLASS_BREAK, 0.4F);
                particles(level, ParticleTypes.SNOWFLAKE, x, y + 2, z, 25, 1.2, 1.5);
                ring(level, ParticleTypes.SOUL_FIRE_FLAME, x, y + 0.1, z, 2.0 + p, -angle, 8);
                if (time % 15 == 0) sound(level, boss, SoundEvents.PLAYER_HURT_FREEZE, 0.6F + p);
            }
        }
    }

    public static void finale(ServerLevel level, GodBoss boss, God god) {
        double x = boss.getX(), y = boss.getY(), z = boss.getZ();
        switch (god) {
            case TLALOC -> {
                bolt(level, x, y, z);
                particles(level, ParticleTypes.SPLASH, x, y + 0.5, z, 600, 3.0, 0.5);
            }
            case HUITZILOPOCHTLI -> {
                particles(level, ParticleTypes.FLASH, x, y + 5, z, 3, 0.2, 0.2);
                particles(level, ParticleTypes.FLAME, x, y + 5, z, 500, 2.0, 2.0);
                sound(level, boss, SoundEvents.GENERIC_EXPLODE, 1.2F);
            }
            case KUKULKAN -> {
                particles(level, ParticleTypes.FLASH, x, y + 6, z, 2, 0.1, 0.1);
                particles(level, ParticleTypes.END_ROD, x, y + 6, z, 250, 1.5, 1.5);
                particles(level, ParticleTypes.TOTEM_OF_UNDYING, x, y + 6, z, 200, 1.5, 1.5);
                sound(level, boss, SoundEvents.FIREWORK_ROCKET_TWINKLE, 1.0F);
            }
            case AH_PUCH -> {
                particles(level, ParticleTypes.SOUL, x, y + 1, z, 120, 2.0, 1.0);
                particles(level, ParticleTypes.SOUL_FIRE_FLAME, x, y + 0.3, z, 200, 2.0, 0.2);
                sound(level, boss, SoundEvents.GENERIC_EXPLODE, 0.5F);
            }
            case THOR -> {
                for (int i = 0; i < 4; i++) bolt(level, x + (i % 2) * 4 - 2, y, z + (i / 2) * 4 - 2);
                particles(level, ParticleTypes.EXPLOSION, x, y + 1, z, 20, 2.0, 1.0);
            }
            case ODIN -> {
                particles(level, ParticleTypes.SQUID_INK, x, y + 2, z, 300, 1.0, 1.0);
                sound(level, boss, SoundEvents.WOLF_GROWL, 0.4F);
            }
            case LOKI -> {
                particles(level, ParticleTypes.TOTEM_OF_UNDYING, x, y + 2, z, 200, 1.0, 1.0);
                sound(level, boss, SoundEvents.ENDERMAN_TELEPORT, 0.6F);
            }
            case HEL -> {
                particles(level, new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BLUE_ICE.defaultBlockState()),
                        x, y + 2, z, 400, 1.0, 1.5);
                sound(level, boss, SoundEvents.GLASS_BREAK, 0.6F);
            }
        }
    }

    private static void bolt(ServerLevel level, double x, double y, double z) {
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
        if (bolt != null) {
            bolt.moveTo(x, y, z);
            bolt.setVisualOnly(true);
            level.addFreshEntity(bolt);
        }
    }

    private static void ring(ServerLevel level, ParticleOptions type, double x, double y, double z,
                             double radius, double start, int points) {
        for (int i = 0; i < points; i++) {
            double a = start + i * Math.PI * 2 / points;
            level.sendParticles(type, x + Math.cos(a) * radius, y, z + Math.sin(a) * radius, 1, 0, 0, 0, 0);
        }
    }

    private static void particles(ServerLevel level, ParticleOptions type, double x, double y, double z,
                                  int count, double spread, double height) {
        level.sendParticles(type, x, y, z, count, spread, height, spread, 0.05D);
    }

    private static void sound(ServerLevel level, GodBoss boss, SoundEvent sound, float pitch) {
        level.playSound(null, boss.blockPosition(), sound, SoundSource.HOSTILE, 3.0F, pitch);
    }
}
