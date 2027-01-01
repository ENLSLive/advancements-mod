package dev.enls.skilltree.client.ui;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.toast.Toast;
import net.minecraft.client.toast.ToastManager;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

@Environment(EnvType.CLIENT)
public class SkillPointToast implements Toast {
    private static final ItemStack ICON = new ItemStack(Items.NETHER_STAR);
    private static final long DURATION_MS = 5000L;

    private final Text title;
    private final Text advancementTitle;

    public SkillPointToast(int amount, Text advancementTitle) {
        this.title = new TranslatableText("skilltree.toast.title", amount);
        this.advancementTitle = advancementTitle;
    }

    @Override
    public Visibility draw(MatrixStack matrices, ToastManager manager, long startTime) {
        manager.getGame().getTextureManager().bindTexture(TOASTS_TEX);
        RenderSystem.color3f(1.0F, 1.0F, 1.0F);
        manager.drawTexture(matrices, 0, 0, 0, 0, this.method_29049(), this.method_29050());
        TextRenderer tr = manager.getGame().textRenderer;
        tr.draw(matrices, title, 30.0F, 7.0F, 0xFFFFAA00);
        if (advancementTitle != null) {
            tr.draw(matrices, tr.trimToWidth(advancementTitle, 125), 30.0F, 18.0F, 0xFFFFFFFF);
        }
        manager.getGame().getItemRenderer().renderInGui(ICON, 8, 8);
        return startTime >= DURATION_MS ? Visibility.HIDE : Visibility.SHOW;
    }
}
