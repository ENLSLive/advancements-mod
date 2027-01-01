package dev.enls.skilltree.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.enls.skilltree.core.Difficulty;
import dev.enls.skilltree.core.Skill;
import dev.enls.skilltree.core.SkillData;
import dev.enls.skilltree.core.Skills;
import dev.enls.skilltree.core.WorldSettings;
import dev.enls.skilltree.network.SkillNetwork;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.LiteralText;

public final class SkillTreeCommand {
    private SkillTreeCommand() {}

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        LiteralArgumentBuilder<ServerCommandSource> difficulty = CommandManager.literal("difficulty");
        for (Difficulty d : Difficulty.values()) {
            difficulty.then(CommandManager.literal(d.id()).executes(ctx -> {
                WorldSettings.change(ctx.getSource().getMinecraftServer(),
                        new WorldSettings.Settings(d));
                SkillNetwork.markAllDirty(ctx.getSource().getMinecraftServer());
                ctx.getSource().sendFeedback(new LiteralText("Skill tree difficulty set to " + d.id()), true);
                return 1;
            }));
        }

        dispatcher.register(CommandManager.literal("skilltree")
                .requires(src -> src.hasPermissionLevel(2))
                .then(CommandManager.literal("points").then(CommandManager.literal("add")
                        .then(CommandManager.argument("amount", IntegerArgumentType.integer())
                                .executes(ctx -> {
                                    int amount = IntegerArgumentType.getInteger(ctx, "amount");
                                    data(ctx.getSource()).addPoints(amount);
                                    ctx.getSource().sendFeedback(new LiteralText("Added " + amount + " skill points"), true);
                                    return 1;
                                }))))
                .then(CommandManager.literal("reset").executes(ctx -> {
                    data(ctx.getSource()).reset();
                    ctx.getSource().sendFeedback(new LiteralText("Skill tree reset"), true);
                    return 1;
                }))
                .then(CommandManager.literal("unlockall").executes(ctx -> {
                    SkillData data = data(ctx.getSource());
                    for (Skill s : Skill.values()) data.setLevel(s, s.maxLevel);
                    ctx.getSource().sendFeedback(new LiteralText("All skills unlocked"), true);
                    return 1;
                }))
                .then(difficulty)
                .then(CommandManager.literal("info").executes(ctx -> {
                    SkillData data = data(ctx.getSource());
                    WorldSettings.Settings settings = WorldSettings.server();
                    ctx.getSource().sendFeedback(new LiteralText("Difficulty: " + settings.difficulty.id()
                            + " | Points: " + data.points() + " (earned " + data.earned() + "), bought: " + data.levels()), false);
                    return 1;
                })));
    }

    private static SkillData data(ServerCommandSource source) throws CommandSyntaxException {
        return Skills.data(source.getPlayer());
    }
}
