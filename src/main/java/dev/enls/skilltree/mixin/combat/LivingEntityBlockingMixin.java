package dev.enls.skilltree.mixin.combat;

import dev.enls.skilltree.core.Skill;
import dev.enls.skilltree.core.Skills;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// just in case a shield gets raised anyway
@Mixin(LivingEntity.class)
public abstract class LivingEntityBlockingMixin {
    @Inject(method = "isBlocking", at = @At("HEAD"), cancellable = true)
    private void skilltree$noBlocking(CallbackInfoReturnable<Boolean> cir) {
        Object self = this;
        if (self instanceof PlayerEntity && !Skills.has((PlayerEntity) self, Skill.SHIELD_BLOCK)) {
            cir.setReturnValue(false);
        }
    }
}
