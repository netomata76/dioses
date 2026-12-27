package com.panteon;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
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
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

public class GodBoss extends Monster {
    public static final int DEATH_TICKS = 100;

    private final God god;
    private final ServerBossEvent bar;
    private final List<Vec3> marks = new ArrayList<>();
    private int markTimer;
    private int cooldown = 60;
    private int turn;

    public GodBoss(EntityType<? extends Monster> type, Level level, God god) {
        super(type, level);
        this.god = god;
        this.xpReward = 500;
        this.bar = new ServerBossEvent(getDisplayName(), BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.PROGRESS);
    }

    public static AttributeSupplier.Builder attributes(God god) {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, god.health)
                .add(Attributes.ATTACK_DAMAGE, god.damage)
                .add(Attributes.MOVEMENT_SPEED, 0.28D)
                .add(Attributes.FOLLOW_RANGE, 40.0D)
                .add(Attributes.ARMOR, 8.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
    }

    public God getGod() {
        return god;
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, true));
        goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 16.0F));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        bar.setProgress(getHealth() / getMaxHealth());

        // Rayos anunciados: caen un segundo despues de aparecer las particulas
        if (!marks.isEmpty()) {
            for (Vec3 mark : marks) particles(ParticleTypes.ELECTRIC_SPARK, mark, 6, 0.6D);
            if (--markTimer <= 0) {
                for (Vec3 mark : marks) {
                    Powers.lightning((ServerLevel) level(), this, mark, (float) god.damage);
                }
                marks.clear();
            }
        }

        LivingEntity target = getTarget();
        if (target == null || !target.isAlive() || --cooldown > 0) return;

        boolean enraged = getHealth() < getMaxHealth() / 2;
        cooldown = enraged ? 60 : 100;
        turn = (turn + 1) % (enraged ? 3 : 2);

        switch (god) {
            case TLALOC -> tlaloc(target);
            case HUITZILOPOCHTLI -> huitzilopochtli(target);
            case KUKULKAN -> kukulkan(target);
            case AH_PUCH -> ahPuch(target);
            case THOR -> thor(target);
            case ODIN -> odin(target);
            case LOKI -> loki(target);
            case HEL -> hel(target);
        }
    }

    private void tlaloc(LivingEntity target) {
        if (turn == 0) { // Ira del rayo
            for (Player p : nearbyPlayers(24)) marks.add(p.position());
            marks.add(target.position().add(3, 0, 0));
            marks.add(target.position().add(-3, 0, 0));
            markTimer = 20;
            sound(SoundEvents.EVOKER_PREPARE_ATTACK);
        } else if (turn == 1) { // Diluvio
            particles(ParticleTypes.SPLASH, position().add(0, 1, 0), 400, 5.0D);
            sound(SoundEvents.GENERIC_SPLASH);
            for (Player p : nearbyPlayers(9)) {
                magic(p, 6);
                effect(p, new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 2));
            }
        } else { // Tlaloques: sus ayudantes
            summon(EntityType.DROWNED, 2, target);
        }
    }

    private void huitzilopochtli(LivingEntity target) {
        if (turn == 0) { // Vuelo del colibri
            Vec3 dir = target.position().subtract(position()).normalize();
            setDeltaMovement(dir.x * 1.8D, 0.35D, dir.z * 1.8D);
            sound(SoundEvents.ENDER_DRAGON_FLAP);
            particles(ParticleTypes.FLAME, position().add(0, 1, 0), 60, 1.0D);
        } else if (turn == 1) { // Xiuhcoatl, la serpiente de fuego
            Powers.fireLine((ServerLevel) level(), this, getEyePosition(),
                    target.getEyePosition().subtract(getEyePosition()).normalize(), 9.0F);
        } else { // Furia del sol
            addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 100, 0));
            addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 100, 1));
            particles(ParticleTypes.FLAME, position().add(0, 1, 0), 200, 3.0D);
            sound(SoundEvents.BLAZE_SHOOT);
            for (Player p : nearbyPlayers(7)) {
                p.setSecondsOnFire(4);
                magic(p, 4);
            }
        }
    }

    private void kukulkan(LivingEntity target) {
        if (turn == 0) { // Viento de la serpiente emplumada
            particles(ParticleTypes.CLOUD, position().add(0, 1, 0), 200, 4.0D);
            sound(SoundEvents.ENDER_DRAGON_FLAP);
            for (Player p : nearbyPlayers(10)) {
                Vec3 away = p.position().subtract(position()).normalize();
                p.setDeltaMovement(away.x * 1.4D, 0.8D, away.z * 1.4D);
                p.hurtMarked = true;
                magic(p, 5);
            }
        } else if (turn == 1) { // Mordida venenosa
            Vec3 dir = target.position().subtract(position()).normalize();
            setDeltaMovement(dir.x * 1.4D, 0.4D, dir.z * 1.4D);
            if (distanceTo(target) < 8) {
                magic(target, 5);
                effect(target, new MobEffectInstance(MobEffects.POISON, 100, 1));
            }
        } else { // Crias de la serpiente
            summon(EntityType.CAVE_SPIDER, 3, target);
        }
    }

    private void ahPuch(LivingEntity target) {
        if (turn == 0) { // Aliento de Xibalba
            particles(ParticleTypes.LARGE_SMOKE, target.position().add(0, 1, 0), 80, 1.0D);
            sound(SoundEvents.WITHER_SHOOT);
            magic(target, 6);
            effect(target, new MobEffectInstance(MobEffects.WITHER, 80, 1));
            effect(target, new MobEffectInstance(MobEffects.DARKNESS, 80, 0));
        } else if (turn == 1) { // Cosecha de almas
            for (Player p : nearbyPlayers(12)) {
                particles(ParticleTypes.SOUL, p.position().add(0, 1, 0), 30, 0.5D);
                if (magic(p, 6)) heal(10.0F);
            }
            sound(SoundEvents.EVOKER_PREPARE_ATTACK);
        } else { // Ejercito de muertos
            summon(EntityType.SKELETON, 3, target);
        }
    }

    private void thor(LivingEntity target) {
        if (turn == 0) { // Lanzamiento de Mjolnir
            beam(target, ParticleTypes.ELECTRIC_SPARK, 9);
            sound(SoundEvents.TRIDENT_THROW);
        } else if (turn == 1) { // Tormenta sobre los jugadores
            for (Player p : nearbyPlayers(24)) marks.add(p.position());
            marks.add(target.position().add(0, 0, 3));
            marks.add(target.position().add(0, 0, -3));
            markTimer = 20;
            sound(SoundEvents.EVOKER_PREPARE_ATTACK);
        } else { // Golpe que hace temblar la tierra
            particles(ParticleTypes.EXPLOSION, position().add(0, 0.5, 0), 30, 4.0D);
            sound(SoundEvents.GENERIC_EXPLODE);
            for (Player p : nearbyPlayers(8)) push(p, 1.2D, 0.9D, 8);
        }
    }

    private void odin(LivingEntity target) {
        if (turn == 0) { // Gungnir nunca falla
            beam(target, ParticleTypes.END_ROD, 11);
            sound(SoundEvents.TRIDENT_THROW);
        } else if (turn == 1) { // Geri y Freki, sus lobos
            summon(EntityType.WOLF, 2, target);
            sound(SoundEvents.WOLF_GROWL);
        } else { // Huginn y Muninn: sombra de cuervos
            particles(ParticleTypes.SQUID_INK, target.position().add(0, 1.5, 0), 120, 1.5D);
            for (Player p : nearbyPlayers(16)) {
                effect(p, new MobEffectInstance(MobEffects.DARKNESS, 100, 0));
                magic(p, 6);
            }
        }
    }

    private void loki(LivingEntity target) {
        if (turn == 0) { // Desaparece y aparece a tu espalda
            particles(ParticleTypes.WITCH, position().add(0, 1.5, 0), 80, 1.0D);
            Vec3 behind = target.position().subtract(target.getLookAngle().multiply(2.5, 0, 2.5));
            randomTeleport(behind.x, target.getY(), behind.z, false);
            addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 30, 0));
            sound(SoundEvents.ENDERMAN_TELEPORT);
        } else if (turn == 1) { // Fuego de Laevateinn
            Powers.fireLine((ServerLevel) level(), this, getEyePosition(),
                    target.getEyePosition().subtract(getEyePosition()).normalize(), 8.0F);
        } else { // Ilusiones
            summon(EntityType.VEX, 3, target);
            effect(target, new MobEffectInstance(MobEffects.CONFUSION, 120, 0));
            sound(SoundEvents.ILLUSIONER_MIRROR_MOVE);
        }
    }

    private void hel(LivingEntity target) {
        if (turn == 0) { // Ventisca
            particles(ParticleTypes.SNOWFLAKE, position().add(0, 1.5, 0), 500, 5.0D);
            sound(SoundEvents.PLAYER_HURT_FREEZE);
            for (Player p : nearbyPlayers(10)) {
                p.setTicksFrozen(p.getTicksRequiredToFreeze() + 120);
                effect(p, new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1));
                magic(p, 5);
            }
        } else if (turn == 1) { // Los muertos de Helheim
            summon(EntityType.STRAY, 3, target);
        } else { // Toque de la muerte
            particles(ParticleTypes.SOUL, target.position().add(0, 1, 0), 60, 0.8D);
            sound(SoundEvents.WITHER_SHOOT);
            if (magic(target, 9)) heal(20.0F);
            effect(target, new MobEffectInstance(MobEffects.WITHER, 80, 0));
        }
    }

    /** Proyectil instantaneo dibujado con particulas; las paredes lo detienen. */
    private void beam(LivingEntity target, ParticleOptions type, float damage) {
        Vec3 start = getEyePosition();
        Vec3 line = target.getEyePosition().subtract(start);
        for (int i = 1; i < 24; i++) particles(type, start.add(line.scale(i / 24.0D)), 3, 0.1D);
        if (hasLineOfSight(target)) magic(target, damage);
    }

    private void push(Player p, double force, double up, float damage) {
        Vec3 away = p.position().subtract(position()).normalize();
        p.setDeltaMovement(away.x * force, up, away.z * force);
        p.hurtMarked = true;
        magic(p, damage);
    }

    private List<Player> nearbyPlayers(double range) {
        return level().getEntitiesOfClass(Player.class, getBoundingBox().inflate(range),
                p -> p.isAlive() && !p.isCreative() && !p.isSpectator());
    }

    private boolean magic(LivingEntity target, float amount) {
        return target.hurt(damageSources().indirectMagic(this, this), amount);
    }

    private void effect(LivingEntity target, MobEffectInstance effect) {
        target.addEffect(effect, this);
    }

    private void summon(EntityType<? extends Mob> type, int count, LivingEntity target) {
        // Limite para que no se llene el templo de ayudantes
        if (level().getEntitiesOfClass(Mob.class, getBoundingBox().inflate(16), m -> m.getType() == type).size() >= 6) return;
        ServerLevel server = (ServerLevel) level();
        for (int i = 0; i < count; i++) {
            BlockPos pos = blockPosition().offset(random.nextInt(5) - 2, 0, random.nextInt(5) - 2);
            Mob mob = type.spawn(server, pos, MobSpawnType.MOB_SUMMONED);
            if (mob != null) mob.setTarget(target);
        }
        particles(ParticleTypes.POOF, position(), 60, 2.0D);
    }

    private void particles(ParticleOptions type, Vec3 pos, int count, double spread) {
        ((ServerLevel) level()).sendParticles(type, pos.x, pos.y, pos.z, count, spread, spread / 3, spread, 0.02D);
    }

    private void sound(SoundEvent sound) {
        playSound(sound, 2.0F, 1.0F);
    }

    /** Muerte larga, con la animacion propia de cada dios. */
    @Override
    protected void tickDeath() {
        deathTime++;
        setDeltaMovement(Vec3.ZERO);
        if (!(level() instanceof ServerLevel server)) return;

        bar.setProgress(0.0F);
        DeathEffects.tick(server, this, god, deathTime);
        if (deathTime >= DEATH_TICKS && !isRemoved()) {
            DeathEffects.finale(server, this, god);
            server.broadcastEntityEvent(this, (byte) 60);
            remove(Entity.RemovalReason.KILLED);
        }
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);
        spawnAtLocation(GodWeapon.enchanted(god));
        spawnAtLocation(Panteon.HEADS.get(god).get());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (hasCustomName()) bar.setName(getDisplayName());
    }

    @Override
    public void setCustomName(Component name) {
        super.setCustomName(name);
        bar.setName(getDisplayName());
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        bar.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        bar.removePlayer(player);
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public boolean canChangeDimensions() {
        return false;
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }
}
