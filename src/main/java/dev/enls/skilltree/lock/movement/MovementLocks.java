package dev.enls.skilltree.lock.movement;

import dev.enls.skilltree.core.Skill;
import dev.enls.skilltree.core.Skills;
import net.minecraft.entity.player.PlayerEntity;

public final class MovementLocks {
    // don't repeat the hint while the key is held
    private static final long ATTEMPT_GAP_TICKS = 20;
    private static final long[] lastAttempt = new long[Skill.values().length];

    private MovementLocks() {}

    public static void register() {
        // all in the movement mixins
    }

    // sprinting in water also needs swim
    public static Skill missingSprintSkill(PlayerEntity player) {
        if (!Skills.has(player, Skill.SPRINT)) return Skill.SPRINT;
        if (player.isTouchingWater() && !Skills.has(player, Skill.SWIM)) return Skill.SWIM;
        return null;
    }

    // you still need sneak to dismount
    public static boolean maySneak(PlayerEntity player) {
        return player.hasVehicle() || Skills.has(player, Skill.SNEAK);
    }

    public static void attempt(PlayerEntity player, Skill skill) {
        if (!player.world.isClient) return;
        long now = player.world.getTime();
        long last = lastAttempt[skill.ordinal()];
        lastAttempt[skill.ordinal()] = now;
        if (now < last || now - last > ATTEMPT_GAP_TICKS) {
            Skills.hint(player, skill);
        }
    }
}
