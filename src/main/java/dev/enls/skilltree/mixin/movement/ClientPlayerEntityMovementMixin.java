package dev.enls.skilltree.mixin.movement;

import dev.enls.skilltree.core.Skill;
import dev.enls.skilltree.lock.movement.MovementLocks;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientPlayerEntity.class)
public abstract class ClientPlayerEntityMovementMixin {
    @Inject(method = "setSprinting", at = @At("HEAD"), cancellable = true)
    private void skilltree$lockSprint(boolean sprinting, CallbackInfo ci) {
        if (!sprinting) return;
        ClientPlayerEntity self = (ClientPlayerEntity) (Object) this;
        Skill missing = MovementLocks.missingSprintSkill(self);
        if (missing != null) {
            MovementLocks.attempt(self, missing);
            ci.cancel();
        }
    }

    @Inject(method = "tickMovement", at = @At("HEAD"))
    private void skilltree$stopLockedSprint(CallbackInfo ci) {
        ClientPlayerEntity self = (ClientPlayerEntity) (Object) this;
        if (self.isSprinting() && MovementLocks.missingSprintSkill(self) != null) {
            self.setSprinting(false);
        }
        // no hint when sinking in water
        if (self.input != null && self.input.sneaking && !self.abilities.flying && !self.isTouchingWater()
                && !MovementLocks.maySneak(self)) {
            MovementLocks.attempt(self, Skill.SNEAK);
        }
    }

    @Inject(method = "isSneaking", at = @At("HEAD"), cancellable = true)
    private void skilltree$lockSneak(CallbackInfoReturnable<Boolean> cir) {
        if (!MovementLocks.maySneak((ClientPlayerEntity) (Object) this)) {
            cir.setReturnValue(false);
        }
    }
}
