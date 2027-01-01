package dev.enls.skilltree.mixin.world;

import dev.enls.skilltree.lock.world.WorldLocksClient;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MinecraftClient.class)
public abstract class MinecraftClientCoordinatesMixin {
    @Inject(method = "hasReducedDebugInfo", at = @At("HEAD"), cancellable = true)
    private void skilltree$hideCoordinates(CallbackInfoReturnable<Boolean> cir) {
        if (WorldLocksClient.hidesCoordinates()) cir.setReturnValue(true);
    }
}
