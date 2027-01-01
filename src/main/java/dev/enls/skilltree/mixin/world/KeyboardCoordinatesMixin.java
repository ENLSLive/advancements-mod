package dev.enls.skilltree.mixin.world;

import dev.enls.skilltree.lock.world.WorldLocksClient;
import net.minecraft.client.Keyboard;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// f3+c and f3+i. overriding the getter would stick after respawning
@Mixin(Keyboard.class)
public abstract class KeyboardCoordinatesMixin {
    @Redirect(method = "processF3", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/network/ClientPlayerEntity;getReducedDebugInfo()Z"), require = 2)
    private boolean skilltree$hideCoordinates(ClientPlayerEntity player) {
        return player.getReducedDebugInfo() || WorldLocksClient.hidesCoordinates();
    }

    // releasing f3 opens it, so close it again
    @Inject(method = "onKey", at = @At("TAIL"))
    private void skilltree$blockDebugScreen(long window, int key, int scancode, int action, int mods, CallbackInfo ci) {
        if (key == 292) WorldLocksClient.closeDebugScreen(true);
    }
}
