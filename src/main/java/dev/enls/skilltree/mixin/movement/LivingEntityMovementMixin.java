package dev.enls.skilltree.mixin.movement;

import dev.enls.skilltree.core.Skill;
import dev.enls.skilltree.core.Skills;
import dev.enls.skilltree.lock.movement.MovementLocks;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.fluid.Fluid;
import net.minecraft.tag.Tag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMovementMixin {
    @Inject(method = "isClimbing", at = @At("HEAD"), cancellable = true)
    private void skilltree$lockClimb(CallbackInfoReturnable<Boolean> cir) {
        Object self = this;
        if (self instanceof PlayerEntity && !Skills.has((PlayerEntity) self, Skill.CLIMB)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "swimUpward", at = @At("HEAD"), cancellable = true)
    private void skilltree$lockSwimUp(Tag<Fluid> fluid, CallbackInfo ci) {
        Object self = this;
        if (self instanceof PlayerEntity && !Skills.has((PlayerEntity) self, Skill.SWIM)) {
            MovementLocks.attempt((PlayerEntity) self, Skill.SWIM);
            ci.cancel();
        }
    }
}
