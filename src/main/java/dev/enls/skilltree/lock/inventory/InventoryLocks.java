package dev.enls.skilltree.lock.inventory;

import dev.enls.skilltree.core.Skill;
import dev.enls.skilltree.core.Skills;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ElytraItem;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;

// 0-8 hotbar, 9-35 main (27-35 is the row above the hotbar), 36-39 armor, 40 offhand
public final class InventoryLocks {
    public static final int OFFHAND_INDEX = 40;

    private InventoryLocks() {}

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                dropLockedItems(player);
            }
        });
    }

    public static int requiredRowLevel(int index) {
        if (index < 9 || index > 35) return 0;
        int row = (index - 9) / 9; // 0 = top
        return 2 - row;
    }

    public static boolean isSlotUsable(PlayerEntity player, int index) {
        if (index >= 9 && index <= 35) return Skills.level(player, Skill.INVENTORY_ROW) >= requiredRowLevel(index);
        if (index == OFFHAND_INDEX) return Skills.has(player, Skill.OFFHAND);
        return true;
    }

    public static boolean allRowsUsable(PlayerEntity player) {
        return Skills.level(player, Skill.INVENTORY_ROW) >= 2;
    }

    public static boolean hasOffhand(PlayerEntity player) {
        return Skills.has(player, Skill.OFFHAND);
    }

    // pumpkins and mob heads are fine
    public static boolean isLockedWearable(ItemStack stack) {
        return stack.getItem() instanceof ArmorItem || stack.getItem() instanceof ElytraItem;
    }

    public static boolean canWear(PlayerEntity player, ItemStack stack) {
        return !isLockedWearable(stack) || Skills.has(player, Skill.ARMOR_WEARING);
    }

    public static Skill lockingSkill(PlayerEntity player, int index, ItemStack stack) {
        if (index >= 9 && index <= 35) {
            return Skills.level(player, Skill.INVENTORY_ROW) >= requiredRowLevel(index) ? null : Skill.INVENTORY_ROW;
        }
        if (index >= 36 && index <= 39) return canWear(player, stack) ? null : Skill.ARMOR_WEARING;
        if (index == OFFHAND_INDEX) return hasOffhand(player) ? null : Skill.OFFHAND;
        return null;
    }

    public static boolean canInsert(PlayerInventory inventory, int index, ItemStack stack) {
        return lockingSkill(inventory.player, index, stack) == null;
    }

    // drop anything in a locked slot, like after /skilltree reset
    public static void dropLockedItems(ServerPlayerEntity player) {
        if (!player.isAlive() || player.isSpectator() || player.isCreative()) return;
        PlayerInventory inv = player.inventory;
        if (!allRowsUsable(player)) {
            for (int i = 9; i <= 35; i++) {
                if (!inv.main.get(i).isEmpty() && !isSlotUsable(player, i)) drop(player, i);
            }
        }
        if (!hasOffhand(player) && !inv.offHand.get(0).isEmpty()) drop(player, OFFHAND_INDEX);
        if (!Skills.has(player, Skill.ARMOR_WEARING)) {
            for (int i = 0; i < 4; i++) {
                ItemStack worn = inv.armor.get(i);
                if (!worn.isEmpty() && isLockedWearable(worn)) drop(player, 36 + i);
            }
        }
    }

    private static void drop(ServerPlayerEntity player, int index) {
        ItemStack stack = player.inventory.removeStack(index);
        if (!stack.isEmpty()) player.dropItem(stack, false, true);
    }
}
