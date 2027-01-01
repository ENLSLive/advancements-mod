package dev.enls.skilltree.lock.world;

import dev.enls.skilltree.core.Skill;
import dev.enls.skilltree.core.Skills;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;

public final class WorldLocks {
    private WorldLocks() {}

    public static void register() {
        // all in the world mixins
    }

    public static boolean blocksPortal(Entity entity) {
        if (!(entity instanceof PlayerEntity)) return false;
        PlayerEntity player = (PlayerEntity) entity;
        if (Skills.has(player, Skill.PORTAL_TRAVEL)) return false;
        if (!player.world.isClient) Skills.hint(player, Skill.PORTAL_TRAVEL);
        return true;
    }
}
