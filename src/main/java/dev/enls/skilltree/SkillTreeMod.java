package dev.enls.skilltree;

import dev.enls.skilltree.command.SkillTreeCommand;
import dev.enls.skilltree.core.SkillConfig;
import dev.enls.skilltree.core.WorldSettings;
import dev.enls.skilltree.lock.combat.CombatLocks;
import dev.enls.skilltree.lock.crafting.CraftingLocks;
import dev.enls.skilltree.lock.hard.HardLocks;
import dev.enls.skilltree.lock.interact.InteractionLocks;
import dev.enls.skilltree.lock.inventory.InventoryLocks;
import dev.enls.skilltree.lock.movement.MovementLocks;
import dev.enls.skilltree.lock.world.WorldLocks;
import dev.enls.skilltree.network.SkillNetwork;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v1.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class SkillTreeMod implements ModInitializer {
    public static final String MOD_ID = "skilltree";
    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        SkillConfig.load();
        SkillNetwork.registerServer();
        ServerLifecycleEvents.SERVER_STARTED.register(WorldSettings::onServerStarted);
        CommandRegistrationCallback.EVENT.register((dispatcher, dedicated) -> SkillTreeCommand.register(dispatcher));

        CraftingLocks.register();
        InteractionLocks.register();
        MovementLocks.register();
        CombatLocks.register();
        InventoryLocks.register();
        WorldLocks.register();
        HardLocks.register();
    }
}
