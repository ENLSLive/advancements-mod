package dev.enls.skilltree.lock.hard;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

@Environment(EnvType.CLIENT)
public final class HardLocksClient {
    private HardLocksClient() {}

    public static void register() {
        // so the hud doesn't show too many bubbles
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player != null) HardLocks.clampAir(client.player);
        });
    }
}
