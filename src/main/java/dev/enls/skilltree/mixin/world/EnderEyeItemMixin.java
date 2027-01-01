package dev.enls.skilltree.mixin.world;

import dev.enls.skilltree.core.Skill;
import dev.enls.skilltree.core.Skills;
import net.minecraft.entity.EyeOfEnderEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.EnderEyeItem;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(EnderEyeItem.class)
public abstract class EnderEyeItemMixin {
    @Redirect(method = "use", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/entity/EyeOfEnderEntity;moveTowards(Lnet/minecraft/util/math/BlockPos;)V"))
    private void skilltree$luckyEyes(EyeOfEnderEntity eye, BlockPos target, World world, PlayerEntity user, Hand hand) {
        eye.moveTowards(target);
        if (Skills.has(user, Skill.LUCKY_EYES)) {
            ((EyeOfEnderEntityAccessor) eye).skilltree$setDropsItem(true);
        }
    }
}
