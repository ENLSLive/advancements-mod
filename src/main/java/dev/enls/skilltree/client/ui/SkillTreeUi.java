package dev.enls.skilltree.client.ui;

import dev.enls.skilltree.core.Skills;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.options.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import org.lwjgl.glfw.GLFW;

@Environment(EnvType.CLIENT)
public final class SkillTreeUi {
    private SkillTreeUi() {}

    static KeyBinding openKey;

    public static void register() {
        openKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.skilltree.open", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_K, "key.categories.skilltree"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openKey.wasPressed()) {
                if (client.player != null && client.currentScreen == null) {
                    client.openScreen(new SkillTreeScreen());
                }
            }
        });

        HudRenderCallback.EVENT.register(SkillTreeUi::renderHud);
    }

    public static void onSync() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.currentScreen instanceof SkillTreeScreen) {
            ((SkillTreeScreen) client.currentScreen).onSync();
        }
    }

    public static void onAward(int amount, Text advancementTitle) {
        MinecraftClient.getInstance().getToastManager().add(new SkillPointToast(amount, advancementTitle));
    }

    private static void renderHud(MatrixStack matrices, float tickDelta) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.currentScreen != null) return;
        if (client.options.hudHidden || client.options.debugEnabled) return;
        int points = Skills.CLIENT.points();
        if (points <= 0) return;
        MutableText text = new TranslatableText("skilltree.screen.points", points);
        if (!openKey.isUnbound()) {
            text.append(" [").append(openKey.getBoundKeyLocalizedText()).append("]");
        }
        client.textRenderer.drawWithShadow(matrices, text, 3, 3, 0xFFFFAA00);
    }
}
