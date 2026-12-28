package com.devorador;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

/** Encantamientos exclusivos del Filo del Fin. */
public class VoidEnchantment extends Enchantment {
    private final int max;

    public VoidEnchantment(int max) {
        super(Enchantment.Rarity.VERY_RARE, EnchantmentCategory.WEAPON, new EquipmentSlot[]{EquipmentSlot.MAINHAND});
        this.max = max;
    }

    @Override
    public int getMaxLevel() {
        return max;
    }

    @Override
    public boolean canEnchant(ItemStack stack) {
        return stack.is(Devorador.WEAPON.get());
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
