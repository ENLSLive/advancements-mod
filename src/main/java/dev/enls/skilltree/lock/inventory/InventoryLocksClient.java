package dev.enls.skilltree.lock.inventory;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.enls.skilltree.core.Skill;
import dev.enls.skilltree.core.Skills;
import dev.enls.skilltree.mixin.inventory.SlotIndexAccessor;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.slot.Slot;

@Environment(EnvType.CLIENT)
public final class InventoryLocksClient {
    private static final int FILL = 0xC0101010;
    private static final int CROSS = 0xFFB02020;

    private InventoryLocksClient() {}

    public static void register() {
        // see HandledScreenMixin
    }

    public static void drawLockedOverlay(MatrixStack matrices, Slot slot) {
        if (!(slot.inventory instanceof PlayerInventory)) return;
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity player = ((PlayerInventory) slot.inventory).player;
        if (player != client.player) return;
        int index = ((SlotIndexAccessor) slot).skilltree$getIndex();
        boolean locked = index >= 36 && index <= 39
                ? !Skills.has(player, Skill.ARMOR_WEARING)
                : !InventoryLocks.isSlotUsable(player, index);
        if (!locked) return;

        int x = slot.x;
        int y = slot.y;
        matrices.push();
        matrices.translate(0, 0, 300); // above items, below tooltips
        RenderSystem.disableDepthTest();
        DrawableHelper.fill(matrices, x, y, x + 16, y + 16, FILL);
        for (int i = 3; i <= 12; i++) {
            DrawableHelper.fill(matrices, x + i, y + i, x + i + 1, y + i + 1, CROSS);
            DrawableHelper.fill(matrices, x + 15 - i, y + i, x + 16 - i, y + i + 1, CROSS);
        }
        RenderSystem.enableDepthTest();
        matrices.pop();
    }
}
