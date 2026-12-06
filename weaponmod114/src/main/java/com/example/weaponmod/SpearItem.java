package com.example.weaponmod;

import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterial;
import net.minecraft.item.UseAction;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

/**
 * A spear with the two attacks of the vanilla spear, minus any throwing:
 *  - Jab:    plain left-click. Quick, light melee hits (handled by the item's attack attributes).
 *  - Charge: hold right-click, release. You lunge forward and hit what is in front of you.
 *            Holding longer (up to 1.5s) means a longer lunge and a harder hit.
 *            The Lunge enchantment adds extra lunge distance and reach.
 */
public class SpearItem extends SwordItem {
    private static final int MIN_CHARGE_TICKS = 10;   // must hold at least 0.5s
    private static final int FULL_CHARGE_TICKS = 30;  // full power at 1.5s
    private static final int COOLDOWN_TICKS = 40;     // 2s before the next charge

    public SpearItem(ToolMaterial material, int attackDamage, float attackSpeed, Settings settings) {
        super(material, attackDamage, attackSpeed, settings);
    }

    @Override
    public UseAction getUseAction(ItemStack stack) {
        return UseAction.SPEAR; // holds the spear out like a trident while charging
    }

    @Override
    public int getMaxUseTime(ItemStack stack) {
        return 72000;
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getStackInHand(hand);
        player.setCurrentHand(hand);
        return new TypedActionResult<>(ActionResult.SUCCESS, stack);
    }

    @Override
    public void onStoppedUsing(ItemStack stack, World world, LivingEntity user, int remainingUseTicks) {
        if (!(user instanceof PlayerEntity)) {
            return;
        }
        PlayerEntity player = (PlayerEntity) user;
        int charge = getMaxUseTime(stack) - remainingUseTicks;
        if (charge < MIN_CHARGE_TICKS) {
            return; // released too early: cancelled
        }
        float power = Math.min(charge, FULL_CHARGE_TICKS) / (float) FULL_CHARGE_TICKS; // 0..1

        double yaw = Math.toRadians(player.yaw);
        double pitch = Math.toRadians(player.pitch);
        double lx = -Math.sin(yaw) * Math.cos(pitch);
        double ly = -Math.sin(pitch);
        double lz = Math.cos(yaw) * Math.cos(pitch);

        // Lunge forward. Runs on both client and server, like the trident's riptide.
        int lunge = EnchantmentHelper.getLevel(WeaponMod.LUNGE, stack); // Lunge enchantment, 0 if none
        double dash = (1.0 + power) * (1.0 + 0.3 * lunge);
        player.addVelocity(lx * dash, player.onGround ? 0.15 : 0.0, lz * dash);

        if (world.isClient) {
            return;
        }

        double reach = 3.0 + 3.0 * power + lunge;
        Box box = player.getBoundingBox().stretch(lx * reach, ly * reach, lz * reach).expand(1.0);
        float damage = (3.0f + getMaterial().getAttackDamage()) * (0.6f + 0.9f * power);
        double horizontal = Math.sqrt(lx * lx + lz * lz);
        int hits = 0;

        for (Entity target : world.getEntities(player, box)) {
            if (!(target instanceof LivingEntity) || !target.isAlive()) {
                continue;
            }
            if (player.distanceTo(target) > reach + 1.0f) {
                continue;
            }
            // Only hit things roughly in front of the player
            double dx = target.x - player.x;
            double dz = target.z - player.z;
            double dist = Math.sqrt(dx * dx + dz * dz);
            if (horizontal > 0.001 && dist > 0.001 && (dx * lx + dz * lz) / (dist * horizontal) < 0.3) {
                continue;
            }
            if (target.damage(DamageSource.player(player), damage)) {
                target.addVelocity(lx * 0.9 * power, 0.3, lz * 0.9 * power);
                hits++;
            }
        }

        Hand hand = player.getActiveHand();
        player.swingHand(hand);
        player.getItemCooldownManager().set(this, COOLDOWN_TICKS);
        stack.damage(Math.max(1, hits), player, p -> p.sendEquipmentBreakStatus(
                hand == Hand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND));
    }
}
