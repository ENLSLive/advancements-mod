package dev.enls.skilltree.mixin.combat;

import dev.enls.skilltree.core.Skill;
import dev.enls.skilltree.core.Skills;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityGroup;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(PlayerEntity.class)
public abstract class PlayerAttackMixin {
    private static final float FIST_DAMAGE = 1.0F;

    @Inject(method = "attack", at = @At("HEAD"), cancellable = true)
    private void skilltree$lockAttack(Entity target, CallbackInfo ci) {
        PlayerEntity self = (PlayerEntity) (Object) this;
        if (Skills.has(self, Skill.ATTACK)) return;
        if (self.world.isClient) Skills.hint(self, Skill.ATTACK);
        ci.cancel();
    }

    // always fist damage
    @Redirect(method = "attack", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/entity/player/PlayerEntity;getAttributeValue(Lnet/minecraft/entity/attribute/EntityAttribute;)D"))
    private double skilltree$fistDamage(PlayerEntity self, EntityAttribute attribute) {
        if (!Skills.has(self, Skill.WEAPON_TRAINING)) return FIST_DAMAGE;
        return self.getAttributeValue(attribute);
    }

    // no sharpness
    @Redirect(method = "attack", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/enchantment/EnchantmentHelper;getAttackDamage(Lnet/minecraft/item/ItemStack;Lnet/minecraft/entity/EntityGroup;)F"))
    private float skilltree$noEnchantDamage(ItemStack stack, EntityGroup group) {
        if (!Skills.has((PlayerEntity) (Object) this, Skill.WEAPON_TRAINING)) return 0.0F;
        return EnchantmentHelper.getAttackDamage(stack, group);
    }

    // no knockback enchant
    @Redirect(method = "attack", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/enchantment/EnchantmentHelper;getKnockback(Lnet/minecraft/entity/LivingEntity;)I"))
    private int skilltree$noEnchantKnockback(LivingEntity entity) {
        if (!Skills.has((PlayerEntity) (Object) this, Skill.WEAPON_TRAINING)) return 0;
        return EnchantmentHelper.getKnockback(entity);
    }

    // no fire aspect
    @Redirect(method = "attack", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/enchantment/EnchantmentHelper;getFireAspect(Lnet/minecraft/entity/LivingEntity;)I"))
    private int skilltree$noFireAspect(LivingEntity entity) {
        if (!Skills.has((PlayerEntity) (Object) this, Skill.WEAPON_TRAINING)) return 0;
        return EnchantmentHelper.getFireAspect(entity);
    }

    // no sweeping, this is only called for the sword check
    @Redirect(method = "attack", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/entity/player/PlayerEntity;getStackInHand(Lnet/minecraft/util/Hand;)Lnet/minecraft/item/ItemStack;"))
    private ItemStack skilltree$noSweep(PlayerEntity self, Hand hand) {
        if (!Skills.has(self, Skill.WEAPON_TRAINING)) return ItemStack.EMPTY;
        return self.getStackInHand(hand);
    }

    // you can't crit while blind, so pretend to be blind
    @Redirect(method = "attack", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/entity/player/PlayerEntity;hasStatusEffect(Lnet/minecraft/entity/effect/StatusEffect;)Z"))
    private boolean skilltree$noCrit(PlayerEntity self, StatusEffect effect) {
        if (!Skills.has(self, Skill.CRITS)) return true;
        return self.hasStatusEffect(effect);
    }
}
