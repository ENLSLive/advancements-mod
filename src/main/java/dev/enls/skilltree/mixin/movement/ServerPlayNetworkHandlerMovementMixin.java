package dev.enls.skilltree.mixin.movement;

import dev.enls.skilltree.core.Skill;
import dev.enls.skilltree.core.Skills;
import dev.enls.skilltree.lock.movement.MovementLocks;
import net.minecraft.server.network.ServerPlayNetworkHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ServerPlayNetworkHandler.class)
public abstract class ServerPlayNetworkHandlerMovementMixin {
    @Redirect(method = "onClientCommand", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/network/ServerPlayerEntity;setSprinting(Z)V"), require = 2)
    private void skilltree$lockSprint(ServerPlayerEntity player, boolean sprinting) {
        player.setSprinting(sprinting && Skills.has(player, Skill.SPRINT));
    }

    @Redirect(method = "onClientCommand", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/network/ServerPlayerEntity;setSneaking(Z)V"), require = 2)
    private void skilltree$lockSneakCommand(ServerPlayerEntity player, boolean sneaking) {
        player.setSneaking(sneaking && MovementLocks.maySneak(player));
    }

    @Redirect(method = "onPlayerInteractEntity", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/network/ServerPlayerEntity;setSneaking(Z)V"))
    private void skilltree$lockSneakInteract(ServerPlayerEntity player, boolean sneaking) {
        player.setSneaking(sneaking && MovementLocks.maySneak(player));
    }
}
