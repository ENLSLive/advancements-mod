package dev.enls.skilltree.mixin.interact;

import dev.enls.skilltree.lock.interact.InteractionLocks;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.ai.brain.Brain;
import net.minecraft.entity.ai.brain.MemoryModuleType;
import net.minecraft.entity.ai.brain.sensor.NearestItemsSensor;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PiglinEntity;
import net.minecraft.server.world.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

// if the piglin picked locked gold, pick again without it
@Mixin(NearestItemsSensor.class)
public abstract class NearestItemsSensorMixin {
    @Inject(method = "sense(Lnet/minecraft/server/world/ServerWorld;Lnet/minecraft/entity/mob/MobEntity;)V", at = @At("TAIL"))
    private void skilltree$ignoreLockedGold(ServerWorld world, MobEntity mob, CallbackInfo ci) {
        if (!(mob instanceof PiglinEntity)) return;
        Brain<?> brain = mob.getBrain();
        Optional<ItemEntity> current = brain.getOptionalMemory(MemoryModuleType.NEAREST_VISIBLE_WANTED_ITEM);
        if (!current.isPresent() || !InteractionLocks.isLockedBarterDrop(current.get())) return;
        List<ItemEntity> list = world.getEntities(ItemEntity.class, mob.getBoundingBox().expand(8.0, 4.0, 8.0), e -> true);
        list.sort(Comparator.comparingDouble(mob::squaredDistanceTo));
        Optional<ItemEntity> replacement = list.stream()
                .filter(e -> !InteractionLocks.isLockedBarterDrop(e))
                .filter(e -> mob.canGather(e.getStack()))
                .filter(e -> e.isInRange(mob, 9.0))
                .filter(mob::canSee)
                .findFirst();
        brain.remember(MemoryModuleType.NEAREST_VISIBLE_WANTED_ITEM, replacement);
    }
}
