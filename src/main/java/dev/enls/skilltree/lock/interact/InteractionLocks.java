package dev.enls.skilltree.lock.interact;

import dev.enls.skilltree.core.Skill;
import dev.enls.skilltree.core.Skills;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.block.AbstractFurnaceBlock;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CakeBlock;
import net.minecraft.block.EnderChestBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.Saddleable;
import net.minecraft.entity.mob.PiglinBrain;
import net.minecraft.entity.mob.PiglinEntity;
import net.minecraft.entity.passive.AbstractTraderEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.PigEntity;
import net.minecraft.entity.passive.StriderEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.entity.vehicle.MinecartEntity;
import net.minecraft.entity.vehicle.StorageMinecartEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.BlockItem;
import net.minecraft.item.BoatItem;
import net.minecraft.item.BucketItem;
import net.minecraft.item.EnderEyeItem;
import net.minecraft.item.EnderPearlItem;
import net.minecraft.item.HoneyBottleItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.Items;
import net.minecraft.item.MilkBucketItem;
import net.minecraft.item.PotionItem;
import net.minecraft.item.ThrowablePotionItem;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tag.ItemTags;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class InteractionLocks {
    private static final Map<Class<?>, Boolean> USE_ON_BLOCK = new ConcurrentHashMap<>();

    private InteractionLocks() {}

    public static void register() {
        UseBlockCallback.EVENT.register(InteractionLocks::onUseBlock);
        UseItemCallback.EVENT.register(InteractionLocks::onUseItem);
        UseEntityCallback.EVENT.register((player, world, hand, entity, hit) -> gate(player, entitySkill(player, entity, hand)));
    }

    private static ActionResult onUseBlock(PlayerEntity player, World world, Hand hand, BlockHitResult hit) {
        if (player.isSpectator()) return ActionResult.PASS;
        BlockPos pos = hit.getBlockPos();
        BlockState state = world.getBlockState(pos);
        ItemStack stack = player.getStackInHand(hand);
        Item item = stack.getItem();

        // same check as vanilla
        boolean holdsSomething = !player.getMainHandStack().isEmpty() || !player.getOffHandStack().isEmpty();
        boolean activates = !(player.shouldCancelInteraction() && holdsSomething);
        if (activates) {
            Skill s = blockSkill(world, pos, state);
            // can't eat cake when full, so it uses the held item instead
            if (s == Skill.APPETITE && !player.canConsume(false)) s = null;
            if (s != null) return gate(player, s);
        }
        if (item == Items.FLINT_AND_STEEL || item == Items.FIRE_CHARGE) return gate(player, Skill.FIRESTARTER);
        if (item instanceof EnderEyeItem) {
            // not on a frame, so this is a throw
            return state.getBlock() == Blocks.END_PORTAL_FRAME ? gate(player, Skill.STRONGHOLD_KEY) : ActionResult.PASS;
        }
        // carrots, potatoes and berries are in BlockItemMixin so you can still eat them
        boolean foodBlockItem = item instanceof BlockItem && item.isFood();
        if (!stack.isEmpty() && !foodBlockItem && overridesUseOnBlock(item)) return gate(player, Skill.HANDS);
        // blocks are handled in AbstractBlockStateMixin, items in onUseItem
        return ActionResult.PASS;
    }

    public static Skill blockSkill(World world, BlockPos pos, BlockState state) {
        Block block = state.getBlock();
        if (block == Blocks.CRAFTING_TABLE) return Skill.WORKBENCH;
        if (block instanceof AbstractFurnaceBlock) return Skill.SMELTING;
        if (block instanceof BedBlock) return Skill.REST;
        if (block instanceof CakeBlock) return Skill.APPETITE;
        if (block instanceof EnderChestBlock) return Skill.CONTAINERS;
        BlockEntity be = world.getBlockEntity(pos);
        if (be instanceof Inventory) return Skill.CONTAINERS;
        return null;
    }

    // does this item do something when used on a block
    private static boolean overridesUseOnBlock(Item item) {
        Boolean cached = USE_ON_BLOCK.get(item.getClass());
        if (cached != null) return cached;
        boolean result = scanUseOnBlock(item.getClass());
        USE_ON_BLOCK.put(item.getClass(), result);
        return result;
    }

    private static boolean scanUseOnBlock(Class<?> c) {
        try {
            for (; c != null && c != Item.class; c = c.getSuperclass()) {
                for (Method m : c.getDeclaredMethods()) {
                    if (Modifier.isStatic(m.getModifiers())) continue;
                    if (m.getReturnType() != ActionResult.class) continue;
                    Class<?>[] params = m.getParameterTypes();
                    if (params.length == 1 && params[0] == ItemUsageContext.class) return true;
                }
            }
            return false;
        } catch (Throwable t) {
            return true; // modded item, no idea
        }
    }

    private static TypedActionResult<ItemStack> onUseItem(PlayerEntity player, World world, Hand hand) {
        ItemStack stack = player.getStackInHand(hand);
        if (player.isSpectator()) return TypedActionResult.pass(stack);
        Skill s = itemSkill(stack);
        if (s == null || Skills.require(player, s)) return TypedActionResult.pass(stack);
        return TypedActionResult.fail(stack);
    }

    private static Skill itemSkill(ItemStack stack) {
        Item item = stack.getItem();
        if (item.isFood()
                || (item instanceof PotionItem && !(item instanceof ThrowablePotionItem))
                || item instanceof MilkBucketItem
                || item instanceof HoneyBottleItem) return Skill.APPETITE;
        if (item instanceof BucketItem) return Skill.HANDS;
        if (item instanceof EnderEyeItem) return Skill.STRONGHOLD_KEY;
        if (item instanceof EnderPearlItem) return Skill.PEARL_THROWING;
        if (item instanceof BoatItem) return Skill.STEER;
        return null;
    }

    public static Skill entitySkill(PlayerEntity player, Entity entity, Hand hand) {
        ItemStack stack = player.getStackInHand(hand);
        if (entity instanceof AbstractTraderEntity) return Skill.TRADING;
        if (entity instanceof BoatEntity || entity instanceof MinecartEntity) return Skill.STEER;
        if (entity instanceof StorageMinecartEntity) return Skill.CONTAINERS;
        if (entity instanceof PigEntity || entity instanceof StriderEntity) {
            // same check as vanilla for mounting
            if (!((AnimalEntity) entity).isBreedingItem(stack) && ((Saddleable) entity).isSaddled() && !entity.hasPassengers()) {
                return Skill.STEER;
            }
            return Skill.HANDS;
        }
        if (entity instanceof PiglinEntity && stack.getItem() == PiglinBrain.BARTERING_ITEM) return Skill.BARTERING;
        return Skill.HANDS;
    }

    public static ActionResult gate(PlayerEntity player, Skill skill) {
        if (skill == null || player.isSpectator()) return ActionResult.PASS;
        return Skills.require(player, skill) ? ActionResult.PASS : ActionResult.FAIL;
    }

    // gold with no thrower (cursor drops, broken chests) counts for the closest player
    public static boolean isLockedBarterDrop(ItemEntity drop) {
        if (drop.world.isClient) return false;
        Item item = drop.getStack().getItem();
        if (item != PiglinBrain.BARTERING_ITEM && !item.isIn(ItemTags.PIGLIN_LOVED)) return false;
        UUID thrower = drop.getThrower();
        MinecraftServer server = drop.world.getServer();
        if (server == null) return false;
        PlayerEntity player = thrower != null ? server.getPlayerManager().getPlayer(thrower) : drop.world.getClosestPlayer(drop, -1);
        if (player == null) return true;
        return !Skills.has(player, Skill.BARTERING);
    }
}
