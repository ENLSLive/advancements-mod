package dev.enls.skilltree.mixin.interact;

import dev.enls.skilltree.lock.interact.InteractionLocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// UseEntityCallback doesn't cover this one
@Mixin(PlayerEntity.class)
public abstract class PlayerEntityInteractMixin {
    @Inject(method = "interact(Lnet/minecraft/entity/Entity;Lnet/minecraft/util/Hand;)Lnet/minecraft/util/ActionResult;",
            at = @At("HEAD"), cancellable = true)
    private void skilltree$lockEntityUse(Entity entity, Hand hand, CallbackInfoReturnable<ActionResult> cir) {
        PlayerEntity player = (PlayerEntity) (Object) this;
        if (InteractionLocks.gate(player, InteractionLocks.entitySkill(player, entity, hand)) == ActionResult.FAIL) {
            cir.setReturnValue(ActionResult.FAIL);
        }
    }
}
