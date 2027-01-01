package dev.enls.skilltree.lock.combat;

import dev.enls.skilltree.core.Skill;
import dev.enls.skilltree.core.Skills;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.item.BowItem;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ShieldItem;
import net.minecraft.util.TypedActionResult;

public final class CombatLocks {
    private CombatLocks() {}

    public static void register() {
        UseItemCallback.EVENT.register((player, world, hand) -> {
            ItemStack stack = player.getStackInHand(hand);
            Skill skill = skillFor(stack.getItem());
            if (skill != null && !Skills.require(player, skill)) {
                return TypedActionResult.fail(stack);
            }
            return TypedActionResult.pass(ItemStack.EMPTY);
        });
    }

    private static Skill skillFor(Item item) {
        if (item instanceof BowItem || item instanceof CrossbowItem) return Skill.ARCHERY;
        if (item instanceof ShieldItem) return Skill.SHIELD_BLOCK;
        return null;
    }
}
