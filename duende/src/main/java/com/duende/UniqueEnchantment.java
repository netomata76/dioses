package com.duende;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

/** Encantamientos que solo admiten la espada o el escudo negros. */
public class UniqueEnchantment extends Enchantment {
    private final int max;
    private final boolean sword;

    public UniqueEnchantment(EnchantmentCategory category, int max, boolean sword) {
        super(Enchantment.Rarity.VERY_RARE, category, new EquipmentSlot[]{EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND});
        this.max = max;
        this.sword = sword;
    }

    @Override
    public int getMaxLevel() {
        return max;
    }

    @Override
    public boolean canEnchant(ItemStack stack) {
        return stack.is(sword ? Duende.SWORD.get() : Duende.SHIELD.get());
    }

    @Override
    public boolean canApplyAtEnchantingTable(ItemStack stack) {
        return canEnchant(stack);
    }

    @Override
    public boolean isTreasureOnly() {
        return true;
    }
}
