package dev.enls.skilltree.mixin.inventory;

import dev.enls.skilltree.lock.inventory.InventoryLocksClient;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.screen.slot.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HandledScreen.class)
public abstract class HandledScreenMixin {
    @Inject(method = "drawSlot", at = @At("RETURN"))
    private void skilltree$lockedOverlay(MatrixStack matrices, Slot slot, CallbackInfo ci) {
        InventoryLocksClient.drawLockedOverlay(matrices, slot);
    }
}
