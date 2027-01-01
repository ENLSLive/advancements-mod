package dev.enls.skilltree.mixin.hard;

import dev.enls.skilltree.core.Skill;
import dev.enls.skilltree.core.Skills;
import java.util.function.Consumer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.BlazeEntity;
import net.minecraft.entity.mob.EndermanEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.context.LootContext;
import net.minecraft.loot.context.LootContextParameters;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LivingEntity.class)
public abstract class LivingEntityLootMixin {
    @Redirect(method = "dropLoot", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/loot/LootTable;generateLoot(Lnet/minecraft/loot/context/LootContext;Ljava/util/function/Consumer;)V"))
    private void skilltree$filterHunterLoot(LootTable table, LootContext context, Consumer<ItemStack> consumer) {
        Object self = this;
        Item blocked = null;
        Skill skill = null;
        if (self instanceof BlazeEntity) {
            blocked = Items.BLAZE_ROD;
            skill = Skill.BLAZE_HUNTER;
        } else if (self instanceof EndermanEntity) {
            blocked = Items.ENDER_PEARL;
            skill = Skill.ENDER_HUNTER;
        }
        PlayerEntity killer = blocked == null ? null : skilltree$killer(context);
        if (killer == null || Skills.has(killer, skill)) {
            table.generateLoot(context, consumer);
            return;
        }
        final Item filtered = blocked;
        table.generateLoot(context, stack -> {
            if (stack.getItem() != filtered) consumer.accept(stack);
        });
    }

    @Unique
    private static PlayerEntity skilltree$killer(LootContext context) {
        PlayerEntity player = context.get(LootContextParameters.LAST_DAMAGE_PLAYER);
        if (player != null) return player;
        Entity attacker = context.get(LootContextParameters.KILLER_ENTITY);
        return attacker instanceof PlayerEntity ? (PlayerEntity) attacker : null;
    }
}
