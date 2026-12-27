package com.panteon;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Poderes que comparten los jefes y sus armas. */
public final class Powers {
    private Powers() {}

    /** Rayo que no quema el templo ni dana a quien lo invoca. */
    public static void lightning(ServerLevel level, LivingEntity owner, Vec3 pos, float damage) {
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
        if (bolt != null) {
            bolt.moveTo(pos);
            bolt.setVisualOnly(true);
            level.addFreshEntity(bolt);
        }
        for (LivingEntity hit : level.getEntitiesOfClass(LivingEntity.class, new AABB(pos, pos).inflate(2.0D),
                e -> e != owner && e.isAlive())) {
            hit.hurt(level.damageSources().indirectMagic(owner, owner), damage);
        }
    }

    public static void fireLine(ServerLevel level, LivingEntity owner, Vec3 start, Vec3 dir, float damage) {
        level.playSound(null, owner.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 2.0F, 0.8F);
        for (int i = 1; i <= 16; i++) {
            Vec3 p = start.add(dir.scale(i));
            level.sendParticles(ParticleTypes.FLAME, p.x, p.y, p.z, 12, 0.25D, 0.25D, 0.25D, 0.01D);
            for (LivingEntity hit : level.getEntitiesOfClass(LivingEntity.class, new AABB(p, p).inflate(0.8D),
                    e -> e != owner && e.isAlive())) {
                hit.setSecondsOnFire(5);
                hit.hurt(level.damageSources().indirectMagic(owner, owner), damage);
            }
        }
    }
}
