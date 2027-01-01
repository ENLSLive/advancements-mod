package dev.enls.skilltree.network;

import dev.enls.skilltree.SkillTreeMod;
import dev.enls.skilltree.core.Skill;
import dev.enls.skilltree.core.SkillConfig;
import dev.enls.skilltree.core.SkillData;
import dev.enls.skilltree.core.SkillPoints;
import dev.enls.skilltree.core.Skills;
import dev.enls.skilltree.core.WorldSettings;
import io.netty.buffer.Unpooled;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.network.ServerSidePacketRegistry;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public final class SkillNetwork {
    public static final Identifier SYNC = new Identifier(SkillTreeMod.MOD_ID, "sync");
    public static final Identifier AWARD = new Identifier(SkillTreeMod.MOD_ID, "award");
    public static final Identifier UNLOCK = new Identifier(SkillTreeMod.MOD_ID, "unlock");

    private SkillNetwork() {}

    public static void registerServer() {
        ServerSidePacketRegistry.INSTANCE.register(UNLOCK, (ctx, buf) -> {
            int ordinal = buf.readVarInt();
            ctx.getTaskQueue().execute(() -> {
                Skill[] all = Skill.values();
                if (ordinal < 0 || ordinal >= all.length) return;
                if (ctx.getPlayer() instanceof ServerPlayerEntity) {
                    ServerPlayerEntity player = (ServerPlayerEntity) ctx.getPlayer();
                    SkillPoints.tryUnlock(player, all[ordinal]);
                    Skills.data(player).dirty = true;
                }
            });
        });

        // sync anyone whose skills changed
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                SkillPoints.initializePlayer(player);
                SkillData data = Skills.data(player);
                if (data.dirty) {
                    data.dirty = false;
                    sendSync(player, data);
                }
            }
        });
    }

    public static void sendSync(ServerPlayerEntity player, SkillData data) {
        PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
        buf.writeVarInt(data.points());
        buf.writeVarInt(data.earned());
        java.util.EnumMap<Skill, Integer> levels = data.levels();
        buf.writeVarInt(levels.size());
        for (java.util.Map.Entry<Skill, Integer> e : levels.entrySet()) {
            buf.writeVarInt(e.getKey().ordinal());
            buf.writeVarInt(e.getValue());
        }
        Skill[] all = Skill.values();
        buf.writeVarInt(all.length);
        for (Skill s : all) buf.writeVarInt(Skills.cost(player, s));
        WorldSettings.Settings settings = WorldSettings.server();
        buf.writeVarInt(settings.difficulty.ordinal());
        SkillConfig config = SkillConfig.get();
        buf.writeVarInt(config.taskPoints);
        buf.writeVarInt(config.goalPoints);
        buf.writeVarInt(config.challengePoints);
        ServerSidePacketRegistry.INSTANCE.sendToPlayer(player, SYNC, buf);
    }

    public static void markAllDirty(net.minecraft.server.MinecraftServer server) {
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) Skills.data(player).dirty = true;
    }

    public static void sendAward(ServerPlayerEntity player, int amount, Text title) {
        if (player.networkHandler == null) return;
        PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
        buf.writeVarInt(amount);
        buf.writeText(title);
        ServerSidePacketRegistry.INSTANCE.sendToPlayer(player, AWARD, buf);
    }
}
