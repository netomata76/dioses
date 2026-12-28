package com.duende;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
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

/** Guerrero negro gigante: su escudo detiene los golpes de frente hasta que ataca. */
public class Warrior extends Monster {
    private static final EntityDataAccessor<Boolean> GUARD =
            SynchedEntityData.defineId(Warrior.class, EntityDataSerializers.BOOLEAN);

    private final ServerBossEvent bar;
    private int cooldown = 80;
    private int open;
    private int turn;

    public Warrior(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 2000;
        this.setMaxUpStep(1.5F);
        this.bar = new ServerBossEvent(getDisplayName(), BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.NOTCHED_10);
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 600.0D)
                .add(Attributes.ATTACK_DAMAGE, 18.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.27D)
                .add(Attributes.ARMOR, 14.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 8.0D)
                .add(Attributes.FOLLOW_RANGE, 48.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(GUARD, true);
    }

    public boolean isGuarding() {
        return entityData.get(GUARD);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, true));
        goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.7D));
        goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 24.0F));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        bar.setProgress(getHealth() / getMaxHealth());
        if (open > 0 && --open == 0) entityData.set(GUARD, true);

        LivingEntity target = getTarget();
        if (target == null || !target.isAlive() || --cooldown > 0) return;

        boolean enraged = getHealth() < getMaxHealth() / 2;
        cooldown = enraged ? 60 : 90;
        turn = (turn + 1) % 3;
        // despues de cada ataque especial baja el escudo un momento
        entityData.set(GUARD, false);
        open = 50;

        ServerLevel server = (ServerLevel) level();
        if (turn == 0) { // embestida con el escudo
            Vec3 dir = target.position().subtract(position()).normalize();
            setDeltaMovement(dir.x * 1.8D, 0.3D, dir.z * 1.8D);
            playSound(SoundEvents.RAVAGER_ROAR, 3.0F, 0.6F);
            if (distanceTo(target) < 9) strike(target, 12.0F, 2.0D);
        } else if (turn == 1) { // tajo circular
            swing(net.minecraft.world.InteractionHand.MAIN_HAND);
            server.sendParticles(ParticleTypes.SWEEP_ATTACK, getX(), getY() + 1.5, getZ(), 40, 4.0, 0.5, 4.0, 0);
            playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 3.0F, 0.5F);
            for (Player p : targets(7)) strike(p, 14.0F, 1.0D);
        } else { // golpe contra el suelo; se evita saltando
            server.sendParticles(ParticleTypes.EXPLOSION, getX(), getY() + 0.3, getZ(), 30, 6.0, 0.1, 6.0, 0);
            server.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 0.3, getZ(), 200, 6.0, 0.1, 6.0, 0.02);
            playSound(SoundEvents.GENERIC_EXPLODE, 3.0F, 0.6F);
            for (Player p : targets(enraged ? 16 : 11)) {
                if (p.onGround()) strike(p, enraged ? 18.0F : 14.0F, 0.6D);
            }
        }
    }

    private java.util.List<Player> targets(double range) {
        return level().getEntitiesOfClass(Player.class, getBoundingBox().inflate(range),
                p -> p.isAlive() && !p.isCreative() && !p.isSpectator());
    }

    private void strike(LivingEntity target, float damage, double force) {
        if (target.hurt(damageSources().mobAttack(this), damage)) {
            target.knockback(force, getX() - target.getX(), getZ() - target.getZ());
            target.hurtMarked = true;
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        Vec3 from = source.getSourcePosition();
        if (!level().isClientSide() && isGuarding() && from != null
                && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            Vec3 toSource = from.subtract(position()).multiply(1, 0, 1).normalize();
            Vec3 facing = Vec3.directionFromRotation(0.0F, yBodyRot);
            if (toSource.dot(facing) > 0.3D) { // golpe de frente: lo para el escudo
                playSound(SoundEvents.SHIELD_BLOCK, 2.0F, 0.6F);
                amount *= 0.1F;
            }
        }
        return super.hurt(source, amount);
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
    public void setCustomName(Component name) {
        super.setCustomName(name);
        bar.setName(getDisplayName());
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);
        spawnAtLocation(BlackSword.enchanted());
        spawnAtLocation(BlackShield.enchanted());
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
