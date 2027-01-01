package dev.enls.skilltree.lock.hard;

import dev.enls.skilltree.core.Skill;
import dev.enls.skilltree.core.Skills;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.minecraft.block.BlockState;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;

public final class HardLocks {
    private static final UUID HEALTHY_ID = UUID.fromString("7c3e2a51-4f0b-4d6e-9a1c-5b8f2d3e6a01");
    private static final UUID FLEET_FOOT_ID = UUID.fromString("7c3e2a51-4f0b-4d6e-9a1c-5b8f2d3e6a02");

    // set up early, both the client and server thread read these
    private static final ItemStack WOOD_PICK = new ItemStack(Items.WOODEN_PICKAXE);
    private static final ItemStack STONE_PICK = new ItemStack(Items.STONE_PICKAXE);
    private static final ItemStack IRON_PICK = new ItemStack(Items.IRON_PICKAXE);
    private static final ItemStack DIAMOND_PICK = new ItemStack(Items.DIAMOND_PICKAXE);

    private HardLocks() {}

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) refresh(player);
        });

        AttackBlockCallback.EVENT.register((player, world, hand, pos, direction) -> {
            if (!world.isClient) {
                BlockState state = world.getBlockState(pos);
                Skill missing = missingMiningSkill(player, state);
                if (missing != null && player.getMainHandStack().isEffectiveOn(state)) Skills.hint(player, missing);
            }
            return ActionResult.PASS;
        });
    }

    private static void refresh(ServerPlayerEntity player) {
        int healthy = Skills.level(player, Skill.HEALTHY);
        setModifier(player, EntityAttributes.GENERIC_MAX_HEALTH, HEALTHY_ID, "Skill tree: Healthy",
                -8.0 + 4.0 * healthy, EntityAttributeModifier.Operation.ADDITION);
        if (player.getHealth() > player.getMaxHealth()) player.setHealth(player.getMaxHealth());

        setModifier(player, EntityAttributes.GENERIC_MOVEMENT_SPEED, FLEET_FOOT_ID, "Skill tree: Fleet Foot",
                Skills.has(player, Skill.FLEET_FOOT) ? 0.1 : 0.0, EntityAttributeModifier.Operation.MULTIPLY_BASE);

        clampAir(player);
    }

    static void clampAir(PlayerEntity player) {
        int max = player.getMaxAir();
        if (player.getAir() > max) player.setAir(max);
    }

    // runs every tick, 0 removes it
    private static void setModifier(PlayerEntity player, EntityAttribute attribute, UUID id, String name,
                                    double amount, EntityAttributeModifier.Operation op) {
        EntityAttributeInstance instance = player.getAttributeInstance(attribute);
        if (instance == null) return;
        EntityAttributeModifier current = instance.getModifier(id);
        if (amount == 0.0) {
            if (current != null) instance.removeModifier(id);
            return;
        }
        if (current != null) {
            if (current.getValue() == amount && current.getOperation() == op) return;
            instance.removeModifier(id);
        }
        instance.addTemporaryModifier(new EntityAttributeModifier(id, name, amount, op));
    }

    // 0 if it doesn't need a pickaxe
    public static int requiredPickaxeTier(BlockState state) {
        if (!state.isToolRequired()) return 0;
        if (WOOD_PICK.isEffectiveOn(state)) return 0;
        if (STONE_PICK.isEffectiveOn(state)) return 1;
        if (IRON_PICK.isEffectiveOn(state)) return 2;
        if (DIAMOND_PICK.isEffectiveOn(state)) return 3;
        return 0;
    }

    public static Skill missingMiningSkill(PlayerEntity player, BlockState state) {
        int tier = requiredPickaxeTier(state);
        if (tier >= 1 && !Skills.has(player, Skill.ORE_MINING)) return Skill.ORE_MINING;
        if (tier >= 2 && !Skills.has(player, Skill.DEEP_MINING)) return Skill.DEEP_MINING;
        return null;
    }
}
