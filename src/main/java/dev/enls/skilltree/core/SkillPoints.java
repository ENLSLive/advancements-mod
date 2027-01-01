package dev.enls.skilltree.core;

import dev.enls.skilltree.network.SkillNetwork;
import net.minecraft.advancement.Advancement;
import net.minecraft.advancement.AdvancementDisplay;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.CraftingScreenHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.Formatting;

public final class SkillPoints {
    private SkillPoints() {}

    public static void onAdvancementDone(ServerPlayerEntity player, Advancement advancement) {
        int amount = pointsFor(player, advancement);
        if (amount <= 0) return;
        Skills.data(player).addPoints(amount);
        SkillNetwork.sendAward(player, amount, advancement.getDisplay().getTitle());
    }

    public static int pointsFor(PlayerEntity player, Advancement advancement) {
        AdvancementDisplay display = advancement.getDisplay();
        // recipe advancements have no display
        if (display == null) return 0;
        return SkillConfig.get(player.world.isClient).pointsFor(display.getFrame()) + keystoneBonus(player, advancement);
    }

    private static int keystoneBonus(PlayerEntity player, Advancement advancement) {
        String path = advancement.getId().getPath();
        int slash = path.indexOf('/');
        if (slash < 0) return 0;
        String tab = path.substring(0, slash);
        int bonus = 0;
        for (Skill s : Skill.values()) {
            if (tab.equals(s.bonusTab()) && Skills.has(player, s)) bonus++;
        }
        return bonus;
    }

    public static void initializePlayer(ServerPlayerEntity player) {
        SkillData data = Skills.data(player);
        if (data.initialized()) return;
        data.markInitialized();
        int start = WorldSettings.server().difficulty.startPoints();
        if (start > 0) data.addPoints(start);
    }

    public enum UnlockResult { OK, FREE, MAXED, MISSING_PREREQ, NOT_ENOUGH_POINTS }

    public static UnlockResult check(PlayerEntity player, Skill skill) {
        if (Skills.isFree(player, skill)) return UnlockResult.FREE;
        SkillData data = Skills.data(player);
        if (data.level(skill) >= skill.maxLevel) return UnlockResult.MAXED;
        for (Skill p : skill.prereqs()) if (!Skills.has(player, p)) return UnlockResult.MISSING_PREREQ;
        if (skill.isKeystone() && branchSkillsOwned(player, skill.branch) < Skill.KEYSTONE_BRANCH_SKILLS) {
            return UnlockResult.MISSING_PREREQ;
        }
        if (data.points() < Skills.cost(player, skill)) return UnlockResult.NOT_ENOUGH_POINTS;
        return UnlockResult.OK;
    }

    public static int branchSkillsOwned(PlayerEntity player, Branch branch) {
        int n = 0;
        for (Skill s : Skill.values()) {
            if (s.branch == branch && !s.isKeystone() && Skills.has(player, s)) n++;
        }
        return n;
    }

    public static UnlockResult tryUnlock(ServerPlayerEntity player, Skill skill) {
        UnlockResult result = check(player, skill);
        if (result != UnlockResult.OK) return result;
        SkillData data = Skills.data(player);
        data.spend(Skills.cost(player, skill));
        data.unlock(skill);
        player.world.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 0.6f, 1.4f);
        player.sendMessage(new TranslatableText("skilltree.unlocked", new TranslatableText(skill.translationKey()))
                .formatted(Formatting.GREEN), true);
        // refresh the crafting result so a new recipe shows up right away
        player.playerScreenHandler.onContentChanged(null);
        if (player.currentScreenHandler instanceof CraftingScreenHandler) {
            player.currentScreenHandler.onContentChanged(null);
        }
        return result;
    }
}
