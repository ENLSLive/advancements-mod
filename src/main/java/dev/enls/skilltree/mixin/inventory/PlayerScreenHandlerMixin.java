package dev.enls.skilltree.mixin.inventory;

import dev.enls.skilltree.core.Skill;
import dev.enls.skilltree.core.Skills;
import dev.enls.skilltree.lock.inventory.InventoryLocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.screen.slot.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

// pretend the slot is full so shift click uses the normal inventory
@Mixin(PlayerScreenHandler.class)
public abstract class PlayerScreenHandlerMixin {
    @Redirect(method = "transferSlot", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/screen/slot/Slot;hasStack()Z", ordinal = 1))
    private boolean skilltree$armorTarget(Slot armorSlot, PlayerEntity player, int index) {
        if (armorSlot.hasStack()) return true;
        ItemStack moving = ((PlayerScreenHandler) (Object) this).getSlot(index).getStack();
        if (!InventoryLocks.canWear(player, moving)) {
            if (player.world.isClient) Skills.hint(player, Skill.ARMOR_WEARING);
            return true;
        }
        return false;
    }

    @Redirect(method = "transferSlot", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/screen/slot/Slot;hasStack()Z", ordinal = 2))
    private boolean skilltree$offhandTarget(Slot offhandSlot, PlayerEntity player, int index) {
        if (offhandSlot.hasStack()) return true;
        if (!InventoryLocks.hasOffhand(player)) {
            if (player.world.isClient) Skills.hint(player, Skill.OFFHAND);
            return true;
        }
        return false;
    }
}
