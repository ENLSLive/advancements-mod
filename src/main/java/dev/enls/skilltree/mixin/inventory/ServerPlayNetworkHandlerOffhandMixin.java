package dev.enls.skilltree.mixin.inventory;

import dev.enls.skilltree.core.Skill;
import dev.enls.skilltree.core.Skills;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.server.network.ServerPlayNetworkHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// F key
@Mixin(ServerPlayNetworkHandler.class)
public abstract class ServerPlayNetworkHandlerOffhandMixin {
    @Shadow public ServerPlayerEntity player;

    @Inject(method = "onPlayerAction", cancellable = true, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/network/ServerPlayerEntity;getStackInHand(Lnet/minecraft/util/Hand;)Lnet/minecraft/item/ItemStack;",
            ordinal = 0))
    private void skilltree$lockedOffhandSwap(PlayerActionC2SPacket packet, CallbackInfo ci) {
        if (!Skills.require(player, Skill.OFFHAND)) ci.cancel();
    }
}
