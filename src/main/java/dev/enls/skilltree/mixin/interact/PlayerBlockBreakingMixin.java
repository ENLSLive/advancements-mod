package dev.enls.skilltree.mixin.interact;

import dev.enls.skilltree.core.Skill;
import dev.enls.skilltree.core.Skills;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameMode;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// same as adventure mode
@Mixin(PlayerEntity.class)
public abstract class PlayerBlockBreakingMixin {
    @Inject(method = "isBlockBreakingRestricted", at = @At("HEAD"), cancellable = true)
    private void skilltree$lockBreaking(World world, BlockPos pos, GameMode gameMode, CallbackInfoReturnable<Boolean> cir) {
        PlayerEntity player = (PlayerEntity) (Object) this;
        if (Skills.has(player, Skill.BREAK_BLOCKS)) return;
        if (world.isClient) Skills.hint(player, Skill.BREAK_BLOCKS);
        cir.setReturnValue(true);
    }
}
