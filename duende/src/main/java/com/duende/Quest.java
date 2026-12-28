package com.duende;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.function.Supplier;

/** Las cinco misiones, en orden. El avance se guarda en cada jugador. */
public enum Quest {
    ZOMBIS(() -> EntityType.ZOMBIE, null, 10, () -> Duende.BOOTS.get()),
    HIERRO(null, () -> Items.IRON_INGOT, 24, () -> Duende.HOOK.get()),
    ESQUELETOS(() -> EntityType.SKELETON, null, 12, () -> Duende.FLUTE.get()),
    PERLAS(null, () -> Items.ENDER_PEARL, 6, () -> Duende.CLOCK.get()),
    GUERRERO(() -> Duende.WARRIOR.get(), null, 1, () -> Duende.CROWN.get());

    private final Supplier<EntityType<?>> prey;
    private final Supplier<Item> wanted;
    public final int goal;
    private final Supplier<Item> reward;

    Quest(Supplier<EntityType<?>> prey, Supplier<Item> wanted, int goal, Supplier<Item> reward) {
        this.prey = prey;
        this.wanted = wanted;
        this.goal = goal;
        this.reward = reward;
    }

    public boolean isHunt() {
        return prey != null;
    }

    public boolean hunts(EntityType<?> type) {
        return prey != null && prey.get() == type;
    }

    public Item wanted() {
        return wanted.get();
    }

    public Item reward() {
        return reward.get();
    }

    public String key() {
        return "quest.duende." + name().toLowerCase(java.util.Locale.ROOT);
    }

    // ---------- datos del jugador (se conservan al morir) ----------
    public static CompoundTag data(Player player) {
        CompoundTag root = player.getPersistentData();
        CompoundTag kept = root.getCompound(Player.PERSISTED_NBT_TAG);
        root.put(Player.PERSISTED_NBT_TAG, kept);
        CompoundTag tag = kept.getCompound(Duende.MODID);
        kept.put(Duende.MODID, tag);
        return tag;
    }
}
