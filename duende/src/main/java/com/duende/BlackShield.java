package com.duende;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.enchantment.Enchantments;

public class BlackShield extends ShieldItem {
    public BlackShield() {
        super(new Item.Properties().durability(1500).rarity(Rarity.EPIC).fireResistant());
    }

    public static ItemStack enchanted() {
        ItemStack stack = new ItemStack(Duende.SHIELD.get());
        stack.enchant(Duende.REPRISAL.get(), 3);
        stack.enchant(Duende.BULWARK.get(), 2);
        stack.enchant(Enchantments.UNBREAKING, 3);
        stack.enchant(Enchantments.MENDING, 1);
        return stack;
    }
}
