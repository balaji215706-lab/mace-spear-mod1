package com.example.weaponmod;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentTarget;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import java.util.function.Predicate;
import java.util.function.Supplier;

/** A simple main-hand weapon enchantment that only accepts the items the predicate allows. */
public class WeaponEnchantment extends Enchantment {
    private final int maxLevel;
    private final Predicate<Item> allowed;
    private final Supplier<Enchantment> exclusiveWith; // may be null

    public WeaponEnchantment(Weight weight, int maxLevel, Predicate<Item> allowed, Supplier<Enchantment> exclusiveWith) {
        super(weight, EnchantmentTarget.WEAPON, new EquipmentSlot[]{EquipmentSlot.MAINHAND});
        this.maxLevel = maxLevel;
        this.allowed = allowed;
        this.exclusiveWith = exclusiveWith;
    }

    public WeaponEnchantment(Weight weight, int maxLevel, Predicate<Item> allowed) {
        this(weight, maxLevel, allowed, null);
    }

    @Override
    public int getMinimumPower(int level) {
        return 5 + (level - 1) * 10;
    }

    @Override
    public int getMaximumPower(int level) {
        return getMinimumPower(level) + 20;
    }

    @Override
    public int getMaximumLevel() {
        return maxLevel;
    }

    /** Controls the anvil / enchanted books: each enchantment only goes on its own weapon type. */
    @Override
    public boolean isAcceptableItem(ItemStack stack) {
        return allowed.test(stack.getItem());
    }

    /**
     * Two enchantments can share an item only if both say they differ from each other.
     * (No @Override on purpose: if the method name differs in your mappings this just does nothing
     * instead of breaking the build, and the two enchantments become combinable.)
     */
    public boolean differs(Enchantment other) {
        if (other == this) {
            return false;
        }
        return exclusiveWith == null || other != exclusiveWith.get();
    }
}
