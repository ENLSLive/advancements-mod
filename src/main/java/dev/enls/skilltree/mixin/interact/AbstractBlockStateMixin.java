package dev.enls.skilltree.mixin.interact;

import dev.enls.skilltree.core.Skill;
import dev.enls.skilltree.core.Skills;
import dev.enls.skilltree.lock.interact.InteractionLocks;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// PASS so you can still eat or throw things while looking at a block
@Mixin(AbstractBlock.AbstractBlockState.class)
public abstract class AbstractBlockStateMixin {
    @Inject(method = "onUse(Lnet/minecraft/world/World;Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/util/Hand;Lnet/minecraft/util/hit/BlockHitResult;)Lnet/minecraft/util/ActionResult;",
            at = @At("HEAD"), cancellable = true)
    private void skilltree$lockActivation(World world, PlayerEntity player, Hand hand, BlockHitResult hit,
                                          CallbackInfoReturnable<ActionResult> cir) {
        if (player == null || Skills.has(player, Skill.HANDS)) return;
        BlockState state = (BlockState) (Object) this;
        if (InteractionLocks.blockSkill(world, hit.getBlockPos(), state) != null) return;
        if (player.getStackInHand(hand).isEmpty()) Skills.hint(player, Skill.HANDS);
        cir.setReturnValue(ActionResult.PASS);
    }
}
