package dev.enls.skilltree.mixin.inventory;

import dev.enls.skilltree.core.Skill;
import dev.enls.skilltree.core.Skills;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ElytraItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ElytraItem.class)
public abstract class ElytraItemMixin {
    @Inject(method = "use", at = @At("HEAD"), cancellable = true)
    private void skilltree$lockedEquip(World world, PlayerEntity user, Hand hand,
                                       CallbackInfoReturnable<TypedActionResult<ItemStack>> cir) {
        if (!Skills.require(user, Skill.ARMOR_WEARING)) cir.setReturnValue(TypedActionResult.fail(user.getStackInHand(hand)));
    }
}
