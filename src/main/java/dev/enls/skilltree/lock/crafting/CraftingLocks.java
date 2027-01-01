package dev.enls.skilltree.lock.crafting;

import dev.enls.skilltree.core.Skill;
import dev.enls.skilltree.core.Skills;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.AxeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.PickaxeItem;
import net.minecraft.item.ShovelItem;
import net.minecraft.item.SwordItem;
import net.minecraft.tag.ItemTags;

public final class CraftingLocks {
    private CraftingLocks() {}

    public static void register() {
        // see CraftingScreenHandlerMixin
    }

    public static Skill gridSkill(CraftingInventory grid) {
        return grid.getWidth() <= 2 ? Skill.POCKET_CRAFTING : Skill.WORKBENCH;
    }

    public static Skill outputSkill(ItemStack result) {
        Item item = result.getItem();
        if (item instanceof PickaxeItem) return Skill.PICKAXES;
        if (item instanceof AxeItem) return Skill.AXES;
        if (item instanceof ShovelItem) return Skill.SHOVELS;
        if (item instanceof SwordItem) return Skill.SWORDS;
        if (item instanceof ArmorItem) return Skill.ARMORSMITH;
        if (item == Blocks.FURNACE.asItem() || item == Blocks.SMOKER.asItem() || item == Blocks.BLAST_FURNACE.asItem()) {
            return Skill.SMELTING;
        }
        if (item == Items.BUCKET) return Skill.BUCKET;
        if (item.isIn(ItemTags.BEDS)) return Skill.BEDS;
        if (item == Items.SHIELD) return Skill.SHIELD;
        if (item == Items.ENDER_EYE) return Skill.ENDER_EYE;
        return null;
    }

    public static ItemStack filterResult(ItemStack result, PlayerEntity player, CraftingInventory grid) {
        if (result.isEmpty()) return result;
        if (!Skills.require(player, gridSkill(grid))) return ItemStack.EMPTY;
        Skill output = outputSkill(result);
        if (output != null && !Skills.require(player, output)) return ItemStack.EMPTY;
        return result;
    }
}
