package dev.enls.skilltree.client.ui;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ScreenTexts;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.StringRenderable;
import net.minecraft.text.TranslatableText;

import java.util.List;

@Environment(EnvType.CLIENT)
public class WorldOptionsScreen extends Screen {
    private static final int BUTTON_W = 200;
    private static final int DESC_LINES = 4;

    private final Screen parent;
    private final CreateWorldOptions options;
    private int titleY, descY;

    public WorldOptionsScreen(Screen parent, CreateWorldOptions options) {
        super(new TranslatableText("skilltree.screen.title"));
        this.parent = parent;
        this.options = options;
    }

    @Override
    protected void init() {
        // title, gap, difficulty, description, gap, done
        int block = 9 + 12 + 20 + 4 + DESC_LINES * 10 + 16 + 20;
        int top = Math.max(6, (height - block) / 2);
        int x = width / 2 - BUTTON_W / 2;
        titleY = top;
        int y = top + 9 + 12;
        addButton(new ButtonWidget(x, y, BUTTON_W, 20, options.difficultyText(), b -> {
            options.difficulty = options.difficulty.next();
            b.setMessage(options.difficultyText());
        }));
        descY = y + 24;
        y = descY + DESC_LINES * 10 + 16;
        addButton(new ButtonWidget(x, y, BUTTON_W, 20, ScreenTexts.DONE, b -> onClose()));
    }

    @Override
    public void onClose() {
        client.openScreen(parent);
    }

    @Override
    public void render(MatrixStack matrices, int mouseX, int mouseY, float delta) {
        renderBackground(matrices);
        drawCenteredText(matrices, textRenderer, title, width / 2, titleY, 0xFFFFFF);
        List<StringRenderable> lines = textRenderer.wrapLines(
                new TranslatableText(options.difficulty.translationKey() + ".desc"), BUTTON_W);
        for (int i = 0; i < lines.size() && i < DESC_LINES; i++) {
            StringRenderable line = lines.get(i);
            textRenderer.drawWithShadow(matrices, line, width / 2 - textRenderer.getWidth(line) / 2.0F,
                    descY + i * 10, 0xFFA0A0A0);
        }
        super.render(matrices, mouseX, mouseY, delta);
    }
}
