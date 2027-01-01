package dev.enls.skilltree.mixin.inventory;

import dev.enls.skilltree.core.Skill;
import dev.enls.skilltree.core.Skills;
import dev.enls.skilltree.lock.inventory.InventoryLocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPointer;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

@Mixin(ArmorItem.class)
public abstract class ArmorItemMixin {
    @Inject(method = "use", at = @At("HEAD"), cancellable = true)
    private void skilltree$lockedEquip(World world, PlayerEntity user, Hand hand,
                                       CallbackInfoReturnable<TypedActionResult<ItemStack>> cir) {
        if (!Skills.require(user, Skill.ARMOR_WEARING)) cir.setReturnValue(TypedActionResult.fail(user.getStackInHand(hand)));
    }

    // dispensers
    @SuppressWarnings({"rawtypes", "unchecked"})
    @Redirect(method = "dispenseArmor", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/World;getEntities(Ljava/lang/Class;Lnet/minecraft/util/math/Box;Ljava/util/function/Predicate;)Ljava/util/List;"))
    private static List skilltree$filterLockedPlayers(World world, Class entityClass, Box box, Predicate predicate,
                                                     BlockPointer pointer, ItemStack armor) {
        List<Entity> list = world.getEntities(entityClass, box, predicate);
        if (!InventoryLocks.isLockedWearable(armor)) return list;
        List<Entity> filtered = new ArrayList<>(list.size());
        for (Entity e : list) {
            if (!(e instanceof PlayerEntity) || InventoryLocks.canWear((PlayerEntity) e, armor)) filtered.add(e);
        }
        return filtered;
    }
}
