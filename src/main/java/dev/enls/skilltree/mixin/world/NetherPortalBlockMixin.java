package dev.enls.skilltree.mixin.world;

import dev.enls.skilltree.lock.world.WorldLocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.NetherPortalBlock;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// also stops the portal overlay
@Mixin(NetherPortalBlock.class)
public abstract class NetherPortalBlockMixin {
    @Inject(method = "onEntityCollision", at = @At("HEAD"), cancellable = true)
    private void skilltree$lockPortal(BlockState state, World world, BlockPos pos, Entity entity, CallbackInfo ci) {
        if (WorldLocks.blocksPortal(entity)) ci.cancel();
    }
}
