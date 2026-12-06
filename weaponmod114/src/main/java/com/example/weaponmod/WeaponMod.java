package com.example.weaponmod;

import net.fabricmc.api.ModInitializer;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterial;
import net.minecraft.item.ToolMaterials;
import net.minecraft.util.Identifier;
import net.minecraft.util.registry.Registry;

public class WeaponMod implements ModInitializer {
    public static final String MOD_ID = "weaponmod";

    /** Spear (max III): longer, farther charge lunge. */
    public static Enchantment LUNGE;
    /** Mace (max III): hitting something launches you upward, then you float down gently. */
    public static Enchantment WIND_BURST;
    /** Mace (max V): extra damage per block you have fallen. */
    public static Enchantment DENSITY;
    /** Mace (max IV): a hit partly ignores the target's armor. Can't be combined with Density. */
    public static Enchantment BREACH;

    // Damage shown = 1 (hand) + material bonus + the number passed in.
    // Attack speed shown = 4 + the number passed in.
    // Material bonus: wood 0, stone 1, iron 2, gold 0, diamond 3.

    /** 10 damage, 0.8 swings/second, slows targets for 2s. */
    public static class MaceItem extends SwordItem {
        private static final float MACE_DAMAGE = 10.0f;

        public MaceItem(ToolMaterial material, int attackDamage, float attackSpeed, Settings settings) {
            super(material, attackDamage, attackSpeed, settings);
        }

        @Override
        public boolean postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
            target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 40, 1));

            // Density: +0.5 damage per level for every block fallen (needs a real fall, not a hop)
            int density = EnchantmentHelper.getLevel(DENSITY, stack);
            float fall = attacker.fallDistance;
            if (density > 0 && fall > 1.5f && !attacker.onGround) {
                bonusHit(attacker, target, attackSource(attacker), 0.5f * density * Math.min(fall, 40.0f));
            }

            // Breach: gives back 15% per level of the damage the target's armor would have blocked,
            // dealt as armor-ignoring damage.
            int breach = EnchantmentHelper.getLevel(BREACH, stack);
            if (breach > 0) {
                float blocked = Math.min(20.0f, target.getArmor()) / 25.0f; // fraction armor absorbs
                bonusHit(attacker, target, DamageSource.magic(attacker, attacker),
                        MACE_DAMAGE * blocked * 0.15f * breach);
            }

            // Wind Burst: Levitation = the launch (0.5s per level), Slow Falling = soft landing.
            int burst = EnchantmentHelper.getLevel(WIND_BURST, stack);
            if (burst > 0) {
                attacker.addStatusEffect(new StatusEffectInstance(StatusEffects.LEVITATION, 10 * burst, 0));
                attacker.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING, 100 + 40 * burst, 0));
            }
            return super.postHit(stack, target, attacker);
        }

        private static DamageSource attackSource(LivingEntity attacker) {
            return attacker instanceof PlayerEntity
                    ? DamageSource.player((PlayerEntity) attacker)
                    : DamageSource.mob(attacker);
        }

        /** Extra damage right after the main hit; resets the target's hurt cooldown so it isn't swallowed. */
        private static void bonusHit(LivingEntity attacker, LivingEntity target, DamageSource source, float amount) {
            if (amount <= 0.0f || !target.isAlive()) {
                return;
            }
            target.timeUntilRegen = 0;
            target.damage(source, amount);
        }
    }

    @Override
    public void onInitialize() {
        LUNGE = enchant("lunge", new WeaponEnchantment(Enchantment.Weight.RARE, 3,
                item -> item instanceof SpearItem));
        WIND_BURST = enchant("wind_burst", new WeaponEnchantment(Enchantment.Weight.RARE, 3,
                item -> item instanceof MaceItem));
        DENSITY = enchant("density", new WeaponEnchantment(Enchantment.Weight.UNCOMMON, 5,
                item -> item instanceof MaceItem, () -> BREACH));
        BREACH = enchant("breach", new WeaponEnchantment(Enchantment.Weight.UNCOMMON, 4,
                item -> item instanceof MaceItem, () -> DENSITY));

        register("iron_mace", new MaceItem(ToolMaterials.IRON, 7, -3.2f, combat()));

        // Spears: jab 3 / 4 / 5 / 3 / 6 damage at 1.6 hits/second, plus the charge attack.
        spear("wooden", ToolMaterials.WOOD);
        spear("stone", ToolMaterials.STONE);
        spear("iron", ToolMaterials.IRON);
        spear("golden", ToolMaterials.GOLD);
        spear("diamond", ToolMaterials.DIAMOND);
    }

    private static Enchantment enchant(String name, Enchantment enchantment) {
        return Registry.register(Registry.ENCHANTMENT, new Identifier(MOD_ID, name), enchantment);
    }

    private static void spear(String tier, ToolMaterial material) {
        register(tier + "_spear", new SpearItem(material, 2, -2.4f, combat()));
    }

    private static Item.Settings combat() {
        return new Item.Settings().group(ItemGroup.COMBAT);
    }

    private static void register(String name, Item item) {
        Registry.register(Registry.ITEM, new Identifier(MOD_ID, name), item);
    }
}
