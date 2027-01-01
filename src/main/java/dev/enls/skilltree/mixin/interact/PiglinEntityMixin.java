package dev.enls.skilltree.mixin.interact;

import dev.enls.skilltree.lock.interact.InteractionLocks;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.mob.PiglinEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PiglinEntity.class)
public abstract class PiglinEntityMixin {
    @Inject(method = "loot(Lnet/minecraft/entity/ItemEntity;)V", at = @At("HEAD"), cancellable = true)
    private void skilltree$refuseLockedGold(ItemEntity item, CallbackInfo ci) {
        if (InteractionLocks.isLockedBarterDrop(item)) ci.cancel();
    }
}
