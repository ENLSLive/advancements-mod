package dev.enls.skilltree.mixin.hard;

import dev.enls.skilltree.lock.hard.HardLocks;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// ores you can't mine yet count as the wrong tool
@Mixin(PlayerEntity.class)
public abstract class PlayerEntityHardMixin {
    @Inject(method = "isUsingEffectiveTool", at = @At("HEAD"), cancellable = true)
    private void skilltree$miningTier(BlockState state, CallbackInfoReturnable<Boolean> cir) {
        if (HardLocks.missingMiningSkill((PlayerEntity) (Object) this, state) != null) cir.setReturnValue(false);
    }
}
