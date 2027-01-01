package dev.enls.skilltree.core;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.Formatting;

public final class Skills {
    // our own skills on the client, filled by the sync packet
    public static final SkillData CLIENT = new SkillData();

    private static final long HINT_COOLDOWN_TICKS = 40;

    private Skills() {}

    public static SkillData data(PlayerEntity player) {
        if (player.world.isClient) return CLIENT;
        return ((SkillHolder) player).skilltree$getSkills();
    }

    public static Difficulty difficulty(PlayerEntity player) {
        return WorldSettings.get(player.world.isClient).difficulty;
    }

    // max if it's free on this difficulty or the player is in creative
    public static int level(PlayerEntity player, Skill skill) {
        if (player == null) return skill.maxLevel;
        if (player.world.isClient && !player.isMainPlayer()) return skill.maxLevel;
        if (player.isCreative() || player.isSpectator()) return skill.maxLevel;
        if (!skill.isLockedOn(difficulty(player))) return skill.maxLevel;
        return data(player).level(skill);
    }

    public static int cost(PlayerEntity player, Skill skill) {
        return SkillConfig.get(player.world.isClient).cost(skill, difficulty(player));
    }

    public static boolean has(PlayerEntity player, Skill skill) {
        return level(player, skill) > 0;
    }

    public static boolean isFree(PlayerEntity player, Skill skill) {
        return !skill.isLockedOn(difficulty(player));
    }

    // has() but tells the player what's missing
    public static boolean require(PlayerEntity player, Skill skill) {
        if (has(player, skill)) return true;
        hint(player, skill);
        return false;
    }

    public static void hint(PlayerEntity player, Skill skill) {
        SkillData data = data(player);
        long now = player.world.getTime();
        if (data.lastHintSkill == skill && now >= data.lastHintTime && now - data.lastHintTime < HINT_COOLDOWN_TICKS) return;
        data.lastHintTime = now;
        data.lastHintSkill = skill;
        Text msg = new TranslatableText("skilltree.locked", new TranslatableText(skill.translationKey()), cost(player, skill))
                .formatted(Formatting.RED);
        player.sendMessage(msg, true);
    }
}
