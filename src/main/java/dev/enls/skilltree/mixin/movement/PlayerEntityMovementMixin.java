package dev.enls.skilltree.mixin.movement;

import dev.enls.skilltree.core.Skill;
import dev.enls.skilltree.core.Skills;
import dev.enls.skilltree.lock.movement.MovementLocks;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerEntity.class)
public abstract class PlayerEntityMovementMixin {
    @Inject(method = "jump", at = @At("HEAD"), cancellable = true)
    private void skilltree$lockJump(CallbackInfo ci) {
        PlayerEntity self = (PlayerEntity) (Object) this;
        // vanilla also "jumps" passengers, don't show the hint for that
        if (!self.hasVehicle() && !Skills.has(self, Skill.HOP)) {
            MovementLocks.attempt(self, Skill.HOP);
            ci.cancel();
        }
    }

    @Inject(method = "checkFallFlying", at = @At("HEAD"), cancellable = true)
    private void skilltree$lockElytra(CallbackInfoReturnable<Boolean> cir) {
        PlayerEntity self = (PlayerEntity) (Object) this;
        if (!Skills.has(self, Skill.HOP)) {
            MovementLocks.attempt(self, Skill.HOP);
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "updateSwimming", at = @At("HEAD"), cancellable = true)
    private void skilltree$lockSwimPose(CallbackInfo ci) {
        PlayerEntity self = (PlayerEntity) (Object) this;
        if (!Skills.has(self, Skill.SWIM)) {
            self.setSwimming(false);
            ci.cancel();
        }
    }
}
