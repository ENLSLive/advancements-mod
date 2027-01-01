package dev.enls.skilltree.mixin.ui;

import dev.enls.skilltree.client.ui.CreateWorldOptions;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.world.CreateWorldScreen;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CreateWorldScreen.class)
public abstract class CreateWorldScreenMixin extends Screen {
    @Unique
    private CreateWorldOptions skilltree$options;

    protected CreateWorldScreenMixin(Text title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void skilltree$addOptionsButton(CallbackInfo ci) {
        // init() runs again when coming back from other screens
        if (skilltree$options == null) skilltree$options = new CreateWorldOptions();
        addButton(skilltree$options.createButton(this, width / 2 + 104, 60));
    }

    @Inject(method = "createLevel", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/MinecraftClient;method_29607(Ljava/lang/String;Lnet/minecraft/world/level/LevelInfo;Lnet/minecraft/util/registry/RegistryTracker$Modifiable;Lnet/minecraft/world/gen/GeneratorOptions;)V"))
    private void skilltree$applyOptions(CallbackInfo ci) {
        if (skilltree$options == null) skilltree$options = new CreateWorldOptions();
        skilltree$options.apply();
    }
}
