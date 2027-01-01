package dev.enls.skilltree.client;

import dev.enls.skilltree.client.ui.SkillTreeUi;
import dev.enls.skilltree.core.Difficulty;
import dev.enls.skilltree.core.Skill;
import dev.enls.skilltree.core.SkillConfig;
import dev.enls.skilltree.core.Skills;
import dev.enls.skilltree.core.WorldSettings;
import dev.enls.skilltree.lock.hard.HardLocksClient;
import dev.enls.skilltree.lock.inventory.InventoryLocksClient;
import dev.enls.skilltree.lock.movement.MovementLocksClient;
import dev.enls.skilltree.lock.world.WorldLocksClient;
import dev.enls.skilltree.network.SkillNetwork;
import io.netty.buffer.Unpooled;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.network.ClientSidePacketRegistry;
import org.spongepowered.asm.mixin.MixinEnvironment;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.text.Text;

import java.util.EnumMap;
import java.util.Map;

@Environment(EnvType.CLIENT)
public class SkillTreeClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientSidePacketRegistry.INSTANCE.register(SkillNetwork.SYNC, (ctx, buf) -> {
            int points = buf.readVarInt();
            int earned = buf.readVarInt();
            int count = buf.readVarInt();
            Skill[] all = Skill.values();
            Map<Skill, Integer> levels = new EnumMap<>(Skill.class);
            for (int i = 0; i < count; i++) {
                int ord = buf.readVarInt();
                int level = buf.readVarInt();
                if (ord >= 0 && ord < all.length) levels.put(all[ord], level);
            }
            int costCount = buf.readVarInt();
            int[] costs = new int[costCount];
            for (int i = 0; i < costCount; i++) costs[i] = buf.readVarInt();
            Difficulty[] diffs = Difficulty.values();
            int diffOrd = buf.readVarInt();
            Difficulty difficulty = diffOrd >= 0 && diffOrd < diffs.length ? diffs[diffOrd] : Difficulty.NORMAL;
            int taskPoints = buf.readVarInt();
            int goalPoints = buf.readVarInt();
            int challengePoints = buf.readVarInt();
            ctx.getTaskQueue().execute(() -> {
                SkillConfig.applySynced(costs, taskPoints, goalPoints, challengePoints);
                WorldSettings.setClient(new WorldSettings.Settings(difficulty));
                Skills.CLIENT.set(points, earned, levels);
                Skills.CLIENT.dirty = false;
                SkillTreeUi.onSync();
            });
        });

        ClientSidePacketRegistry.INSTANCE.register(SkillNetwork.AWARD, (ctx, buf) -> {
            int amount = buf.readVarInt();
            Text title = buf.readText();
            ctx.getTaskQueue().execute(() -> SkillTreeUi.onAward(amount, title));
        });

        // clear the last world's skills when leaving
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.world == null && !Skills.CLIENT.isEmpty()) {
                Skills.CLIENT.reset();
                Skills.CLIENT.dirty = false;
            }
        });

        SkillTreeUi.register();
        MovementLocksClient.register();
        InventoryLocksClient.register();
        WorldLocksClient.register();
        HardLocksClient.register();

        // ./gradlew runAuditClient: load every mixin, then quit
        if (Boolean.getBoolean("skilltree.audit")) {
            ClientLifecycleEvents.CLIENT_STARTED.register(client -> {
                MixinEnvironment.getCurrentEnvironment().audit();
                dev.enls.skilltree.SkillTreeMod.LOGGER.info("SKILLTREE AUDIT OK");
                client.scheduleStop();
            });
        }
    }

    public static void requestUnlock(Skill skill) {
        PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
        buf.writeVarInt(skill.ordinal());
        ClientSidePacketRegistry.INSTANCE.sendToServer(SkillNetwork.UNLOCK, buf);
    }
}
