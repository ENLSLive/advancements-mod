package dev.enls.skilltree.mixin.inventory;

import dev.enls.skilltree.lock.inventory.InventoryLocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.collection.DefaultedList;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// same as vanilla but skips locked slots
@Mixin(PlayerInventory.class)
public abstract class PlayerInventoryMixin {
    @Shadow @Final public DefaultedList<ItemStack> main;
    @Shadow @Final public PlayerEntity player;
    @Shadow public int selectedSlot;

    @Shadow private boolean canStackAddMore(ItemStack existingStack, ItemStack stack) { throw new AssertionError(); }
    @Shadow public abstract ItemStack getStack(int slot);

    @Inject(method = "getEmptySlot", at = @At("HEAD"), cancellable = true)
    private void skilltree$emptySlot(CallbackInfoReturnable<Integer> cir) {
        if (InventoryLocks.allRowsUsable(player)) return;
        for (int i = 0; i < main.size(); i++) {
            if (main.get(i).isEmpty() && InventoryLocks.isSlotUsable(player, i)) {
                cir.setReturnValue(i);
                return;
            }
        }
        cir.setReturnValue(-1);
    }

    @Inject(method = "getOccupiedSlotWithRoomForStack", at = @At("HEAD"), cancellable = true)
    private void skilltree$slotWithRoom(ItemStack stack, CallbackInfoReturnable<Integer> cir) {
        boolean offhand = InventoryLocks.hasOffhand(player);
        if (offhand && InventoryLocks.allRowsUsable(player)) return;
        if (InventoryLocks.isSlotUsable(player, selectedSlot) && canStackAddMore(getStack(selectedSlot), stack)) {
            cir.setReturnValue(selectedSlot);
            return;
        }
        if (offhand && canStackAddMore(getStack(InventoryLocks.OFFHAND_INDEX), stack)) {
            cir.setReturnValue(InventoryLocks.OFFHAND_INDEX);
            return;
        }
        for (int i = 0; i < main.size(); i++) {
            if (InventoryLocks.isSlotUsable(player, i) && canStackAddMore(main.get(i), stack)) {
                cir.setReturnValue(i);
                return;
            }
        }
        cir.setReturnValue(-1);
    }
}
