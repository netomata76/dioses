package com.duende;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** El duende que reparte misiones. No se puede matar y se queda en su sitio. */
public class Goblin extends PathfinderMob {
    public Goblin(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        setPersistenceRequired();
        setCustomName(Component.translatable("entity.duende.duende"));
        setCustomNameVisible(true);
    }

    public static AttributeSupplier.Builder attributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 40.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new LookAtPlayerGoal(this, Player.class, 10.0F));
        goalSelector.addGoal(2, new RandomLookAroundGoal(this));
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && super.hurt(source, amount);
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    protected InteractionResult mobInteract(Player user, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        if (user instanceof ServerPlayer player) talk(player);
        return InteractionResult.sidedSuccess(level().isClientSide());
    }

    private void talk(ServerPlayer player) {
        CompoundTag data = Quest.data(player);
        int index = data.getInt("mision");
        playSound(SoundEvents.VILLAGER_AMBIENT, 1.0F, 1.6F);

        if (index >= Quest.values().length) {
            say(player, Component.translatable("msg.duende.done"));
            return;
        }
        Quest quest = Quest.values()[index];

        if (!data.getBoolean("activa")) {
            data.putBoolean("activa", true);
            data.putInt("avance", 0);
            say(player, Component.translatable(quest.key()));
            if (quest == Quest.GUERRERO) give(player, new ItemStack(Duende.HORN.get()));
            return;
        }

        int progress = quest.isHunt() ? data.getInt("avance") : count(player, quest.wanted());
        if (progress < quest.goal) {
            say(player, Component.translatable("msg.duende.progress", progress, quest.goal));
            say(player, Component.translatable(quest.key()));
            // si perdio el cuerno, se lo repone
            if (quest == Quest.GUERRERO && count(player, Duende.HORN.get()) == 0) {
                give(player, new ItemStack(Duende.HORN.get()));
            }
            return;
        }

        if (!quest.isHunt()) {
            player.getInventory().clearOrCountMatchingItems(s -> s.is(quest.wanted()), quest.goal,
                    player.inventoryMenu.getCraftSlots());
        }
        give(player, new ItemStack(quest.reward()));
        data.putInt("mision", index + 1);
        data.putBoolean("activa", false);
        say(player, Component.translatable("msg.duende.reward", new ItemStack(quest.reward()).getHoverName()));
        player.giveExperienceLevels(5 + index * 3);
        ((ServerLevel) level()).sendParticles(ParticleTypes.HAPPY_VILLAGER, getX(), getY() + 1, getZ(), 30, 0.6, 0.6, 0.6, 0);
        playSound(SoundEvents.PLAYER_LEVELUP, 1.0F, 1.2F);
    }

    private static int count(Player player, Item item) {
        return player.getInventory().countItem(item);
    }

    private static void give(Player player, ItemStack stack) {
        if (!player.getInventory().add(stack)) player.drop(stack, false);
    }

    private static void say(ServerPlayer player, Component text) {
        player.sendSystemMessage(Component.translatable("msg.duende.prefix").append(text));
    }
}
