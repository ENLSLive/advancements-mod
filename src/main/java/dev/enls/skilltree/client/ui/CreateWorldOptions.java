package dev.enls.skilltree.client.ui;

import dev.enls.skilltree.core.Difficulty;
import dev.enls.skilltree.core.SkillConfig;
import dev.enls.skilltree.core.WorldSettings;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.LiteralText;
import net.minecraft.text.MutableText;
import net.minecraft.text.StringRenderable;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.Formatting;

import java.util.ArrayList;
import java.util.List;

@Environment(EnvType.CLIENT)
public final class CreateWorldOptions {
    public Difficulty difficulty = SkillConfig.get().defaultDifficulty;

    public void apply() {
        WorldSettings.setPendingNewWorld(new WorldSettings.Settings(difficulty));
    }

    Text difficultyText() {
        return new TranslatableText("skilltree.createworld.difficulty", new TranslatableText(difficulty.translationKey()));
    }

    public ButtonWidget createButton(Screen parent, int x, int y) {
        return new IconButton(parent, x, y);
    }

    private final class IconButton extends ButtonWidget {
        private final ItemStack icon = new ItemStack(Items.NETHER_STAR);
        private final Screen parent;

        IconButton(Screen parent, int x, int y) {
            super(x, y, 20, 20, LiteralText.EMPTY,
                    b -> MinecraftClient.getInstance().openScreen(new WorldOptionsScreen(parent, CreateWorldOptions.this)));
            this.parent = parent;
        }

        @Override
        public void renderButton(MatrixStack matrices, int mouseX, int mouseY, float delta) {
            super.renderButton(matrices, mouseX, mouseY, delta);
            MinecraftClient.getInstance().getItemRenderer().renderInGui(icon, x + 2, y + 2);
            if (isHovered()) {
                List<StringRenderable> lines = new ArrayList<>();
                lines.add(new TranslatableText("skilltree.screen.title").formatted(Formatting.GOLD));
                lines.add(difficultyText());
                parent.renderTooltip(matrices, lines, mouseX, mouseY);
            }
        }

        @Override
        protected MutableText getNarrationMessage() {
            return new TranslatableText("gui.narrate.button", new TranslatableText("skilltree.screen.title"));
        }
    }
}
