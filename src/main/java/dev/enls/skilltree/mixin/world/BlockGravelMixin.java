package dev.enls.skilltree.mixin.world;

import dev.enls.skilltree.core.Skill;
import dev.enls.skilltree.core.Skills;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

// only when an entity breaks it
@Mixin(Block.class)
public abstract class BlockGravelMixin {
    @Inject(method = "getDroppedStacks(Lnet/minecraft/block/BlockState;Lnet/minecraft/server/world/ServerWorld;"
            + "Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/entity/BlockEntity;"
            + "Lnet/minecraft/entity/Entity;Lnet/minecraft/item/ItemStack;)Ljava/util/List;",
            at = @At("RETURN"), cancellable = true)
    private static void skilltree$noFlint(BlockState state, ServerWorld world, BlockPos pos, BlockEntity blockEntity,
                                          Entity entity, ItemStack tool, CallbackInfoReturnable<List<ItemStack>> cir) {
        if (!state.isOf(Blocks.GRAVEL) || !(entity instanceof PlayerEntity)) return;
        if (Skills.has((PlayerEntity) entity, Skill.GRAVEL_LUCK)) return;
        List<ItemStack> drops = cir.getReturnValue();
        boolean changed = false;
        List<ItemStack> result = new ArrayList<>(drops.size());
        for (ItemStack stack : drops) {
            if (stack.getItem() == Items.FLINT) {
                result.add(new ItemStack(Items.GRAVEL, stack.getCount()));
                changed = true;
            } else {
                result.add(stack);
            }
        }
        if (changed) cir.setReturnValue(result);
    }
}
