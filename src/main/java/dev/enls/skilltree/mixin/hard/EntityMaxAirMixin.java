package dev.enls.skilltree.mixin.hard;

import dev.enls.skilltree.core.Skill;
import dev.enls.skilltree.core.SkillHolder;
import dev.enls.skilltree.core.Skills;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityMaxAirMixin {
    @Inject(method = "getMaxAir", at = @At("RETURN"), cancellable = true)
    private void skilltree$halfAir(CallbackInfoReturnable<Integer> cir) {
        Object self = this;
        if (!(self instanceof PlayerEntity)) return;
        // called from the constructor before the player is ready
        if (((SkillHolder) self).skilltree$getSkills() == null) return;
        if (!Skills.has((PlayerEntity) self, Skill.BREATH_CONTROL)) cir.setReturnValue(cir.getReturnValueI() / 2);
    }
}
