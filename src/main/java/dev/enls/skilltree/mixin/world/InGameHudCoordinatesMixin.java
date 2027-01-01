package dev.enls.skilltree.mixin.world;

import dev.enls.skilltree.lock.world.WorldLocksClient;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

// the f3 crosshair shows directions
@Mixin(InGameHud.class)
public abstract class InGameHudCoordinatesMixin {
    @Redirect(method = "renderCrosshair", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/network/ClientPlayerEntity;getReducedDebugInfo()Z"))
    private boolean skilltree$hideCoordinates(ClientPlayerEntity player) {
        return player.getReducedDebugInfo() || WorldLocksClient.hidesCoordinates();
    }
}
