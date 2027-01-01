package dev.enls.skilltree.mixin.inventory;

import dev.enls.skilltree.lock.inventory.InventoryLocks;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// the armor slots in PlayerScreenHandler
@Mixin(targets = "net.minecraft.screen.PlayerScreenHandler$1")
public abstract class ArmorSlotMixin {
    @Inject(method = "canInsert", at = @At("HEAD"), cancellable = true)
    private void skilltree$lockedArmor(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        Slot self = (Slot) (Object) this;
        if (self.inventory instanceof PlayerInventory
                && !InventoryLocks.canWear(((PlayerInventory) self.inventory).player, stack)) {
            cir.setReturnValue(false);
        }
    }
}
