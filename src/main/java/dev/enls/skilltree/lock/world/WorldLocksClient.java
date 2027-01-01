package dev.enls.skilltree.lock.world;

import dev.enls.skilltree.core.Skill;
import dev.enls.skilltree.core.Skills;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;

@Environment(EnvType.CLIENT)
public final class WorldLocksClient {
    private WorldLocksClient() {}

    public static void register() {
        // f3 could already be open when joining
        ClientTickEvents.END_CLIENT_TICK.register(client -> closeDebugScreen(false));
    }

    public static void closeDebugScreen(boolean hint) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!client.options.debugEnabled || !hidesCoordinates()) return;
        client.options.debugEnabled = false;
        client.options.debugProfilerEnabled = false;
        client.options.debugTpsEnabled = false;
        if (hint) Skills.hint(client.player, Skill.COORDINATES);
    }

    public static boolean hidesCoordinates() {
        MinecraftClient client = MinecraftClient.getInstance();
        return client.player != null && !Skills.has(client.player, Skill.COORDINATES);
    }
}
