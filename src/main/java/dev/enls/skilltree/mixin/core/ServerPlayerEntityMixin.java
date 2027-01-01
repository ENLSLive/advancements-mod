package dev.enls.skilltree.mixin.core;

import dev.enls.skilltree.core.SkillHolder;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayerEntity.class)
public abstract class ServerPlayerEntityMixin {
    // keep skills on death and when leaving the end
    @Inject(method = "copyFrom", at = @At("TAIL"))
    private void skilltree$copySkills(ServerPlayerEntity oldPlayer, boolean alive, CallbackInfo ci) {
        ((SkillHolder) this).skilltree$getSkills().copyFrom(((SkillHolder) oldPlayer).skilltree$getSkills());
    }
}
