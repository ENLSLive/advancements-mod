package dev.enls.skilltree.mixin.inventory;

import dev.enls.skilltree.lock.inventory.InventoryLocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.recipe.InputSlotFiller;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// don't count locked slots as free, or the recipe book deletes items
@Mixin(InputSlotFiller.class)
public abstract class InputSlotFillerMixin {
    @Shadow protected PlayerInventory inventory;

    @Inject(method = "getFreeInventorySlots", at = @At("HEAD"), cancellable = true)
    private void skilltree$countUsableSlots(CallbackInfoReturnable<Integer> cir) {
        PlayerEntity player = inventory.player;
        if (InventoryLocks.allRowsUsable(player)) return;
        int free = 0;
        for (int i = 0; i < inventory.main.size(); i++) {
            if (inventory.main.get(i).isEmpty() && InventoryLocks.isSlotUsable(player, i)) free++;
        }
        cir.setReturnValue(free);
    }
}
