package com.duende;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

/** Material de las botas y la corona. */
public enum Gear implements ArmorMaterial {
    BOOTS("viento", 3), CROWN("corona", 3);

    private final String name;
    private final int defense;

    Gear(String name, int defense) {
        this.name = name;
        this.defense = defense;
    }

    @Override
    public int getDurabilityForType(ArmorItem.Type type) {
        return 600;
    }

    @Override
    public int getDefenseForType(ArmorItem.Type type) {
        return defense;
    }

    @Override
    public int getEnchantmentValue() {
        return 20;
    }

    @Override
    public SoundEvent getEquipSound() {
        return SoundEvents.ARMOR_EQUIP_GOLD;
    }

    @Override
    public Ingredient getRepairIngredient() {
        return Ingredient.of(Items.EMERALD);
    }

    @Override
    public String getName() {
        return Duende.MODID + ":" + name;
    }

    @Override
    public float getToughness() {
        return 2.0F;
    }

    @Override
    public float getKnockbackResistance() {
        return 0.0F;
    }
}
