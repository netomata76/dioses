package com.devorador;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;

/** Los tres secuaces del Devorador. */
public class Minion extends Monster {
    public enum Kind {
        ACOLITO("acolito", 40, 6, 0.26, 4, 0.6F, 1.95F),
        GUARDIAN("guardian", 120, 14, 0.22, 14, 1.2F, 2.9F),
        ACECHADOR("acechador", 50, 9, 0.36, 4, 0.7F, 2.3F);

        public final String id;
        final double health, damage, speed, armor;
        final float width, height;

        Kind(String id, double health, double damage, double speed, double armor, float width, float height) {
            this.id = id;
            this.health = health;
            this.damage = damage;
            this.speed = speed;
            this.armor = armor;
            this.width = width;
            this.height = height;
        }
    }

    private final Kind kind;
    private int cooldown = 40;

    public Minion(EntityType<? extends Monster> type, Level level, Kind kind) {
        super(type, level);
        this.kind = kind;
        this.xpReward = kind == Kind.GUARDIAN ? 40 : 15;
    }

    public static AttributeSupplier.Builder attributes(Kind kind) {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, kind.health)
                .add(Attributes.ATTACK_DAMAGE, kind.damage)
                .add(Attributes.MOVEMENT_SPEED, kind.speed)
                .add(Attributes.ARMOR, kind.armor)
                .add(Attributes.FOLLOW_RANGE, 32.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, kind == Kind.GUARDIAN ? 0.9D : 0.1D);
    }

    /** Aparicion natural en el Abismo, nunca sobre la arena. */
    public static boolean canSpawn(EntityType<Minion> type, ServerLevelAccessor level, MobSpawnType reason,
                                   BlockPos pos, RandomSource random) {
        if (Math.abs(pos.getX()) < 100 && Math.abs(pos.getZ()) < 140) return false;
        return Monster.checkAnyLightMonsterSpawnRules(type, level, reason, pos, random);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, false));
        goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 12.0F));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        LivingEntity target = getTarget();
        if (target == null || --cooldown > 0) return;
        cooldown = 70;
        ServerLevel server = (ServerLevel) level();
        switch (kind) {
            case ACOLITO -> { // rayo de vacio a distancia
                if (!hasLineOfSight(target) || distanceTo(target) > 24) return;
                Vec3 line = target.getEyePosition().subtract(getEyePosition());
                for (int i = 1; i < 20; i++) {
                    Vec3 p = getEyePosition().add(line.scale(i / 20.0D));
                    server.sendParticles(ParticleTypes.WITCH, p.x, p.y, p.z, 2, 0.05, 0.05, 0.05, 0);
                }
                target.hurt(damageSources().indirectMagic(this, this), 7.0F);
                playSound(SoundEvents.EVOKER_CAST_SPELL, 1.0F, 1.2F);
            }
            case GUARDIAN -> { // golpe sismico
                if (distanceTo(target) > 6) return;
                server.sendParticles(ParticleTypes.EXPLOSION, getX(), getY() + 0.3, getZ(), 8, 2.0, 0.1, 2.0, 0);
                playSound(SoundEvents.GENERIC_EXPLODE, 1.0F, 0.7F);
                for (Player p : server.getEntitiesOfClass(Player.class, getBoundingBox().inflate(5),
                        p -> !p.isCreative() && !p.isSpectator())) {
                    if (p.hurt(damageSources().mobAttack(this), 8.0F)) {
                        p.setDeltaMovement(p.getDeltaMovement().add(0, 0.7D, 0));
                        p.hurtMarked = true;
                    }
                }
            }
            case ACECHADOR -> { // aparece a tu espalda
                Vec3 behind = target.position().subtract(target.getLookAngle().multiply(2.0D, 0, 2.0D));
                if (randomTeleport(behind.x, target.getY(), behind.z, true)) {
                    playSound(SoundEvents.ENDERMAN_TELEPORT, 1.0F, 1.4F);
                }
            }
        }
    }

    @Override
    public boolean doHurtTarget(Entity entity) {
        boolean hit = super.doHurtTarget(entity);
        if (hit && kind == Kind.ACECHADOR && entity instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, 0), this);
        }
        return hit;
    }
}
