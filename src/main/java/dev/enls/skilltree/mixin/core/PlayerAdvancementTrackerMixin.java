package dev.enls.skilltree.mixin.core;

import dev.enls.skilltree.core.SkillPoints;
import net.minecraft.advancement.Advancement;
import net.minecraft.advancement.AdvancementRewards;
import net.minecraft.advancement.PlayerAdvancementTracker;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerAdvancementTracker.class)
public abstract class PlayerAdvancementTrackerMixin {
    @Shadow
    private ServerPlayerEntity owner;

    // only runs when an advancement is finished
    @Inject(method = "grantCriterion", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/advancement/AdvancementRewards;apply(Lnet/minecraft/server/network/ServerPlayerEntity;)V"))
    private void skilltree$onDone(Advancement advancement, String criterionName, CallbackInfoReturnable<Boolean> cir) {
        SkillPoints.onAdvancementDone(owner, advancement);
    }
}
