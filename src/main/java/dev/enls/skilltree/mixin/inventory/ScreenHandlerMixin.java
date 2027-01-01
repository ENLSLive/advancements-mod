package dev.enls.skilltree.mixin.inventory;

import dev.enls.skilltree.core.Skill;
import dev.enls.skilltree.core.Skills;
import dev.enls.skilltree.lock.inventory.InventoryLocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

// number keys and F skip canInsert, so block them here
@Mixin(ScreenHandler.class)
public abstract class ScreenHandlerMixin {
    @Shadow @Final public List<Slot> slots;

    @Inject(method = "onSlotClick", at = @At("HEAD"), cancellable = true)
    private void skilltree$lockedSlotClick(int slotIndex, int button, SlotActionType actionType, PlayerEntity player,
                                           CallbackInfoReturnable<ItemStack> cir) {
        if (actionType == SlotActionType.SWAP && !InventoryLocks.isSlotUsable(player, button)) {
            if (player.world.isClient) Skills.hint(player, button == InventoryLocks.OFFHAND_INDEX ? Skill.OFFHAND : Skill.INVENTORY_ROW);
            cir.setReturnValue(ItemStack.EMPTY);
            return;
        }
        if (!player.world.isClient) return;
        if (actionType != SlotActionType.PICKUP && actionType != SlotActionType.SWAP) return;
        if (slotIndex < 0 || slotIndex >= slots.size()) return;
        Slot slot = slots.get(slotIndex);
        if (!(slot.inventory instanceof PlayerInventory)) return;
        PlayerInventory inv = (PlayerInventory) slot.inventory;
        ItemStack incoming = actionType == SlotActionType.SWAP ? inv.getStack(button) : inv.getCursorStack();
        if (incoming.isEmpty()) return;
        Skill locking = InventoryLocks.lockingSkill(inv.player, ((SlotIndexAccessor) slot).skilltree$getIndex(), incoming);
        if (locking != null) Skills.hint(player, locking);
    }
}
