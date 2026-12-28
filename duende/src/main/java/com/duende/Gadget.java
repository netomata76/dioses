package com.duende;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.List;

/** Objetos magicos que se usan con clic derecho. */
public class Gadget extends Item {
    public enum Kind { HOOK, FLUTE, CLOCK, HORN, COIN }

    private final Kind kind;

    public Gadget(Kind kind) {
        super(new Item.Properties().stacksTo(kind == Kind.COIN ? 16 : 1).rarity(Rarity.RARE));
        this.kind = kind;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player user, InteractionHand hand) {
        ItemStack stack = user.getItemInHand(hand);
        if (!(user instanceof ServerPlayer player)) return InteractionResultHolder.success(stack);
        ServerLevel server = (ServerLevel) level;

        boolean used = switch (kind) {
            case HOOK -> hook(player);
            case FLUTE -> flute(server, player);
            case CLOCK -> home(player);
            case HORN -> horn(server, player);
            case COIN -> call(server, player, stack);
        };
        if (!used) return InteractionResultHolder.fail(stack);
        int wait = switch (kind) {
            case HOOK -> 30;
            case FLUTE -> 600;
            case CLOCK -> 1200;
            case HORN -> 200;
            case COIN -> 20;
        };
        player.getCooldowns().addCooldown(this, wait);
        return InteractionResultHolder.consume(stack);
    }

    private boolean hook(ServerPlayer player) {
        HitResult hit = player.pick(40.0D, 0.0F, false);
        if (hit.getType() == HitResult.Type.MISS) return false;
        Vec3 line = hit.getLocation().subtract(player.position());
        Vec3 pull = line.normalize().scale(Math.min(3.0D, 0.6D + line.length() * 0.09D)).add(0, 0.35D, 0);
        player.setDeltaMovement(pull);
        player.hurtMarked = true;
        player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 60, 0));
        sound(player, SoundEvents.FISHING_BOBBER_THROW);
        return true;
    }

    private boolean flute(ServerLevel level, ServerPlayer player) {
        for (Player p : level.getEntitiesOfClass(Player.class, player.getBoundingBox().inflate(10))) {
            p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 2));
            p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 600, 1));
        }
        level.sendParticles(ParticleTypes.NOTE, player.getX(), player.getY() + 2, player.getZ(), 40, 2, 1, 2, 1);
        sound(player, SoundEvents.NOTE_BLOCK_FLUTE.value());
        return true;
    }

    /** Lleva a la cama o, si no hay, al punto de inicio del mundo. */
    private boolean home(ServerPlayer player) {
        ServerLevel level = player.server.getLevel(player.getRespawnDimension());
        BlockPos pos = player.getRespawnPosition();
        if (level == null || pos == null) {
            level = player.server.overworld();
            pos = level.getSharedSpawnPos();
        }
        player.teleportTo(level, pos.getX() + 0.5D, pos.getY() + 1, pos.getZ() + 0.5D, player.getYRot(), 0.0F);
        sound(player, SoundEvents.ENDERMAN_TELEPORT);
        return true;
    }

    private boolean horn(ServerLevel level, ServerPlayer player) {
        if (!level.getEntitiesOfClass(Warrior.class, player.getBoundingBox().inflate(64)).isEmpty()) return false;
        Vec3 look = Vec3.directionFromRotation(0.0F, player.getYRot());
        BlockPos pos = BlockPos.containing(player.position().add(look.scale(10)));
        // necesita espacio: sube hasta encontrar un hueco de 3 x 6 x 3
        for (int up = 0; up < 12; up++) {
            BlockPos at = pos.above(up);
            Warrior warrior = Duende.WARRIOR.get().create(level);
            if (warrior == null) return false;
            warrior.moveTo(at.getX() + 0.5D, at.getY(), at.getZ() + 0.5D, player.getYRot() + 180.0F, 0.0F);
            if (level.noCollision(warrior)) {
                warrior.setPersistenceRequired();
                level.addFreshEntity(warrior);
                sound(player, SoundEvents.RAID_HORN.value());
                return true;
            }
        }
        player.displayClientMessage(Component.translatable("msg.duende.space"), true);
        return false;
    }

    private boolean call(ServerLevel level, ServerPlayer player, ItemStack stack) {
        Vec3 look = Vec3.directionFromRotation(0.0F, player.getYRot());
        BlockPos pos = BlockPos.containing(player.position().add(look.scale(2)));
        if (Duende.GOBLIN.get().spawn(level, pos, MobSpawnType.EVENT) == null) return false;
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5, 30, 0.5, 0.5, 0.5, 0);
        if (!player.getAbilities().instabuild) stack.shrink(1);
        return true;
    }

    private void sound(Player player, SoundEvent sound) {
        player.level().playSound(null, player.blockPosition(), sound, SoundSource.PLAYERS, 2.0F, 1.0F);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(getDescriptionId() + ".tooltip"));
    }
}
