package dev.enls.skilltree.mixin.ui;

import dev.enls.skilltree.core.SkillPoints;
import net.minecraft.advancement.Advancement;
import net.minecraft.advancement.AdvancementDisplay;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.advancement.AdvancementTab;
import net.minecraft.client.gui.screen.advancement.AdvancementWidget;
import net.minecraft.text.StringRenderable;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.Formatting;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

@Mixin(AdvancementWidget.class)
public abstract class AdvancementWidgetMixin {
    @Shadow @Final @Mutable private List<StringRenderable> description;
    @Shadow @Final @Mutable private int width;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void skilltree$addPointsLine(AdvancementTab tab, MinecraftClient client, Advancement advancement,
                                         AdvancementDisplay display, CallbackInfo ci) {
        if (client.player == null) return;
        int points = SkillPoints.pointsFor(client.player, advancement);
        if (points <= 0) return;
        Text line = new TranslatableText("skilltree.toast.title", points).formatted(Formatting.GOLD);
        List<StringRenderable> lines = new ArrayList<>(description);
        lines.add(line);
        description = lines;
        width = Math.max(width, client.textRenderer.getWidth(line) + 8);
    }
}
