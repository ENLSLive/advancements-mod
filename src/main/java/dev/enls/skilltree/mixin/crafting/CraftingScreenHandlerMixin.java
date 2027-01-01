package dev.enls.skilltree.mixin.crafting;

import dev.enls.skilltree.lock.crafting.CraftingLocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.inventory.CraftingResultInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.CraftingScreenHandler;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

// used by both the crafting table and the 2x2 grid
@Mixin(CraftingScreenHandler.class)
public abstract class CraftingScreenHandlerMixin {
    @ModifyVariable(method = "updateResult", at = @At("STORE"), ordinal = 0)
    private static ItemStack skilltree$gateResult(ItemStack stack, int syncId, World world, PlayerEntity player,
                                                  CraftingInventory craftingInventory, CraftingResultInventory resultInventory) {
        return CraftingLocks.filterResult(stack, player, craftingInventory);
    }
}
