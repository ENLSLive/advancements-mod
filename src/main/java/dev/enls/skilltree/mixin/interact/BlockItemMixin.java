package dev.enls.skilltree.mixin.interact;

import dev.enls.skilltree.core.Skill;
import dev.enls.skilltree.core.Skills;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.util.ActionResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockItem.class)
public abstract class BlockItemMixin {
    private static final String USE_ON_BLOCK = "useOnBlock(Lnet/minecraft/item/ItemUsageContext;)Lnet/minecraft/util/ActionResult;";

    // can't plant it, but can still eat it
    @Inject(method = USE_ON_BLOCK, at = @At("HEAD"), cancellable = true)
    private void skilltree$noPlantingWithoutHands(ItemUsageContext context, CallbackInfoReturnable<ActionResult> cir) {
        if (((Item) (Object) this).isFood() && !Skills.has(context.getPlayer(), Skill.HANDS)) {
            cir.setReturnValue(ActionResult.PASS);
        }
    }

    // vanilla eats it here without going through UseItemCallback
    @Inject(method = USE_ON_BLOCK, cancellable = true, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/item/BlockItem;use(Lnet/minecraft/world/World;Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/util/Hand;)Lnet/minecraft/util/TypedActionResult;"))
    private void skilltree$eatThroughItemUse(ItemUsageContext context, CallbackInfoReturnable<ActionResult> cir) {
        if (!Skills.has(context.getPlayer(), Skill.APPETITE)) cir.setReturnValue(ActionResult.PASS);
    }
}
