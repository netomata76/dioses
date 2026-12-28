package com.devorador;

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
import net.minecraft.tags.DamageTypeTags;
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
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/** Nyxar, el Devorador de Mundos. Tres fases. */
public class Boss extends Monster {
    public static final int DEATH_TICKS = 200;

    private final ServerBossEvent bar;
    private final List<Vec3> marks = new ArrayList<>();
    private int markTimer;
    private int pull;
    private int cooldown = 80;
    private int turn;
    private boolean shieldUsed;

    public Boss(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 30000;
        this.setMaxUpStep(1.5F);
        this.bar = new ServerBossEvent(getDisplayName(), BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.NOTCHED_6);
        this.bar.setDarkenScreen(true);
    }

    /** 1000 de vida (el maximo del juego es 1024); con la reduccion de dano equivale a unos 1650. */
    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 1000.0D)
                .add(Attributes.ATTACK_DAMAGE, 22.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.FOLLOW_RANGE, 80.0D)
                .add(Attributes.ARMOR, 16.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 12.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, true));
        goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 40.0F));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }

    private int phase() {
        float life = getHealth() / getMaxHealth();
        return life > 0.66F ? 1 : life > 0.33F ? 2 : 3;
    }

    private List<EndCrystal> crystals() {
        return level().getEntitiesOfClass(EndCrystal.class, getBoundingBox().inflate(80));
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        ServerLevel server = (ServerLevel) level();
        bar.setProgress(getHealth() / getMaxHealth());

        // Nunca se pierde en el vacio
        if (getY() < Arena.Y - 10 && level().dimension() == Devorador.ABISMO) {
            teleportTo(0.5D, Arena.Y + 4, -12.5D);
            setDeltaMovement(Vec3.ZERO);
        }

        // Al bajar a 2/3 de vida levanta un escudo de cristales
        if (!shieldUsed && phase() > 1) {
            shieldUsed = true;
            for (BlockPos pos : Arena.CRYSTALS) {
                BlockPos at = level().dimension() == Devorador.ABISMO ? pos
                        : blockPosition().offset(pos.getX() / 2, 4, pos.getZ() / 2);
                EndCrystal crystal = new EndCrystal(server, at.getX() + 0.5D, at.getY(), at.getZ() + 0.5D);
                crystal.setShowBottom(false);
                server.addFreshEntity(crystal);
            }
            say("msg.devorador.shield");
            sound(SoundEvents.END_PORTAL_SPAWN);
        }
        if (tickCount % 5 == 0) {
            for (EndCrystal crystal : crystals()) crystal.setBeamTarget(blockPosition());
        }

        if (!marks.isEmpty()) {
            for (Vec3 mark : marks) particles(ParticleTypes.DRAGON_BREATH, mark, 10, 1.0D);
            if (--markTimer <= 0) {
                for (Vec3 mark : marks) meteor(mark);
                marks.clear();
            }
        }

        if (pull > 0) blackHole();

        // Si no queda nadie peleando, recupera la vida
        if (tickCount % 20 == 0 && players(80).isEmpty()) heal(20.0F);

        LivingEntity target = getTarget();
        if (target == null || !target.isAlive() || --cooldown > 0) return;

        int phase = phase();
        cooldown = 90 - phase * 20;
        turn = (turn + 1) % (phase == 1 ? 3 : 5);
        switch (turn) {
            case 0 -> volley();
            case 1 -> meteors(phase);
            case 2 -> slam(target);
            case 3 -> {
                pull = 60;
                sound(SoundEvents.WARDEN_SONIC_CHARGE);
            }
            default -> summon(target);
        }
    }

    private void volley() {
        Vec3 from = position().add(0, 5.5D, 0);
        for (Player p : players(48)) {
            Vec3 line = p.getEyePosition().subtract(from);
            for (int i = 1; i < 30; i++) particles(ParticleTypes.WITCH, from.add(line.scale(i / 30.0D)), 3, 0.1D);
            if (hasLineOfSight(p)) {
                magic(p, 14.0F);
                p.addEffect(new MobEffectInstance(MobEffects.WITHER, 100, 1), this);
            }
        }
        sound(SoundEvents.WITHER_SHOOT);
    }

    private void meteors(int phase) {
        for (Player p : players(48)) {
            marks.add(p.position());
            for (int i = 0; i < phase * 3; i++) {
                marks.add(p.position().add(random.nextInt(17) - 8, 0, random.nextInt(17) - 8));
            }
        }
        markTimer = 30;
        sound(SoundEvents.EVOKER_PREPARE_ATTACK);
    }

    /** Explota sin romper bloques. */
    private void meteor(Vec3 pos) {
        particles(ParticleTypes.EXPLOSION_EMITTER, pos, 1, 0.0D);
        level().playSound(null, BlockPos.containing(pos), SoundEvents.GENERIC_EXPLODE, getSoundSource(), 2.0F, 0.8F);
        for (Player p : players(48)) {
            if (p.position().distanceTo(pos) < 3.5D) magic(p, 18.0F);
        }
    }

    private void slam(LivingEntity target) {
        particles(ParticleTypes.REVERSE_PORTAL, position().add(0, 2, 0), 100, 1.0D);
        teleportTo(target.getX(), target.getY(), target.getZ());
        particles(ParticleTypes.SONIC_BOOM, position().add(0, 1, 0), 8, 2.0D);
        sound(SoundEvents.WARDEN_SONIC_BOOM);
        for (Player p : players(10)) {
            Vec3 away = p.position().subtract(position()).normalize();
            p.setDeltaMovement(away.x * 1.2D, 0.8D, away.z * 1.2D);
            p.hurtMarked = true;
            magic(p, 16.0F);
        }
    }

    private void blackHole() {
        pull--;
        Vec3 center = position().add(0, 3.5D, 0);
        particles(ParticleTypes.PORTAL, center, 60, 3.0D);
        for (Player p : players(32)) {
            Vec3 in = center.subtract(p.position()).normalize().scale(0.09D);
            p.setDeltaMovement(p.getDeltaMovement().add(in));
            p.hurtMarked = true;
        }
        if (pull == 0) {
            particles(ParticleTypes.EXPLOSION, center, 30, 4.0D);
            sound(SoundEvents.GENERIC_EXPLODE);
            for (Player p : players(8)) magic(p, 20.0F);
        }
    }

    private void summon(LivingEntity target) {
        Minion.Kind[] kinds = Minion.Kind.values();
        Minion.Kind kind = phase() == 3 ? kinds[random.nextInt(kinds.length)] : Minion.Kind.ACOLITO;
        EntityType<? extends Mob> type = Devorador.MINIONS.get(kind).get();
        if (level().getEntitiesOfClass(Mob.class, getBoundingBox().inflate(40), m -> m instanceof Minion).size() >= 6) return;
        for (int i = 0; i < 3; i++) {
            BlockPos pos = blockPosition().offset(random.nextInt(7) - 3, 0, random.nextInt(7) - 3);
            Mob mob = type.spawn((ServerLevel) level(), pos, MobSpawnType.MOB_SUMMONED);
            if (mob != null) mob.setTarget(target);
        }
        sound(SoundEvents.ENDERMAN_SCREAM);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            if (!level().isClientSide() && !crystals().isEmpty()) {
                particles(ParticleTypes.ENCHANTED_HIT, position().add(0, 2, 0), 20, 1.0D);
                return false;
            }
            // resiste el 40% y ningun golpe quita mas de 40
            amount = Math.min(amount * 0.6F, 40.0F);
        }
        return super.hurt(source, amount);
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return false;
    }

    @Override
    public void die(DamageSource source) {
        // el botin siempre cae sobre la arena, no en el vacio
        if (level().dimension() == Devorador.ABISMO) teleportTo(0.5D, Arena.Y + 4, -12.5D);
        super.die(source);
        if (!level().isClientSide()) {
            for (EndCrystal crystal : crystals()) crystal.discard();
        }
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);
        spawnAtLocation(Devorador.HEAD_ITEM.get());
        spawnAtLocation(new net.minecraft.world.item.ItemStack(Devorador.FRAG_BLADE.get(), 3));
        spawnAtLocation(Devorador.FRAG_HILT.get());
        spawnAtLocation(Devorador.FRAG_CORE.get());
        spawnAtLocation(new net.minecraft.world.item.ItemStack(Devorador.KEY.get()));
    }

    @Override
    protected void tickDeath() {
        deathTime++;
        setDeltaMovement(Vec3.ZERO);
        if (!(level() instanceof ServerLevel)) return;

        bar.setProgress(0.0F);
        Vec3 center = position().add(0, 2 + deathTime * 0.02D, 0);
        particles(ParticleTypes.REVERSE_PORTAL, center, 40, 1.5D);
        for (int i = 0; i < 6; i++) {
            double a = deathTime * 0.2D + i * Math.PI / 3;
            double r = 8.0D * (1.0D - deathTime / (double) DEATH_TICKS);
            particles(ParticleTypes.END_ROD, center.add(Math.cos(a) * r, 0, Math.sin(a) * r), 1, 0.0D);
        }
        if (deathTime % 20 == 0) {
            particles(ParticleTypes.EXPLOSION, center, 6, 2.0D);
            sound(SoundEvents.GENERIC_EXPLODE);
        }
        if (deathTime == 1) sound(SoundEvents.ENDER_DRAGON_DEATH);
        if (deathTime >= DEATH_TICKS && !isRemoved()) {
            particles(ParticleTypes.EXPLOSION_EMITTER, center, 8, 3.0D);
            particles(ParticleTypes.FLASH, center, 5, 1.0D);
            remove(Entity.RemovalReason.KILLED);
        }
    }

    private List<Player> players(double range) {
        return level().getEntitiesOfClass(Player.class, getBoundingBox().inflate(range),
                p -> p.isAlive() && !p.isCreative() && !p.isSpectator());
    }

    private void magic(LivingEntity target, float amount) {
        target.hurt(damageSources().indirectMagic(this, this), amount);
    }

    private void say(String key) {
        for (Player p : players(96)) p.displayClientMessage(Component.translatable(key), false);
    }

    private void particles(ParticleOptions type, Vec3 pos, int count, double spread) {
        ((ServerLevel) level()).sendParticles(type, pos.x, pos.y, pos.z, count, spread, spread / 3, spread, 0.02D);
    }

    private void sound(SoundEvent sound) {
        playSound(sound, 4.0F, 0.7F);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("escudoUsado", shieldUsed);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        shieldUsed = tag.getBoolean("escudoUsado");
        if (hasCustomName()) bar.setName(getDisplayName());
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
