package dev.enls.skilltree.core;

import net.minecraft.item.Item;
import net.minecraft.item.Items;

import java.util.Locale;

// order here = order in the tree
public enum Skill {
    // body
    APPETITE(Branch.BODY, Lock.NORMAL, 1, 1, Items.COOKED_BEEF),
    REST(Branch.BODY, Lock.NORMAL, 1, 1, Items.RED_BED, "APPETITE"),
    HEALTHY(Branch.BODY, Lock.HARD, 2, 2, Items.GOLDEN_APPLE),
    BREATH_CONTROL(Branch.BODY, Lock.HARD, 1, 1, Items.PUFFERFISH),
    FARMERS_WISDOM(Branch.BODY, Lock.KEYSTONE, 3, 1, Items.HAY_BLOCK),
    // movement
    HOP(Branch.MOVEMENT, Lock.NORMAL, 1, 1, Items.RABBIT_FOOT),
    SPRINT(Branch.MOVEMENT, Lock.ALWAYS, 1, 2, 1, Items.SUGAR, "HOP"),
    SNEAK(Branch.MOVEMENT, Lock.NORMAL, 1, 1, Items.LEATHER_BOOTS),
    SWIM(Branch.MOVEMENT, Lock.NORMAL, 1, 1, Items.WATER_BUCKET),
    CLIMB(Branch.MOVEMENT, Lock.NORMAL, 1, 1, Items.LADDER),
    STEER(Branch.MOVEMENT, Lock.ALWAYS, 1, 1, Items.OAK_BOAT),
    FLEET_FOOT(Branch.MOVEMENT, Lock.KEYSTONE, 3, 1, Items.FEATHER),
    // hands
    BREAK_BLOCKS(Branch.HANDS, Lock.NORMAL, 1, 1, Items.WOODEN_PICKAXE),
    HANDS(Branch.HANDS, Lock.ALWAYS, 1, 1, Items.GRASS_BLOCK),
    CONTAINERS(Branch.HANDS, Lock.ALWAYS, 1, 1, Items.CHEST, "HANDS"),
    TRADING(Branch.HANDS, Lock.ALWAYS, 1, 1, Items.EMERALD, "CONTAINERS"),
    BARTERING(Branch.HANDS, Lock.ALWAYS, 1, 2, 1, Items.GOLD_INGOT, "CONTAINERS"),
    FIRESTARTER(Branch.HANDS, Lock.ALWAYS, 1, 1, Items.FLINT_AND_STEEL, "HANDS"),
    OFFHAND(Branch.HANDS, Lock.NORMAL, 1, 1, Items.TOTEM_OF_UNDYING),
    INVENTORY_ROW(Branch.HANDS, Lock.NORMAL, 1, 2, Items.BARREL),
    NETHER_SCHOLAR(Branch.HANDS, Lock.KEYSTONE, 3, 1, Items.NETHERRACK),
    // crafting
    POCKET_CRAFTING(Branch.CRAFTING, Lock.NORMAL, 1, 1, Items.OAK_PLANKS),
    WORKBENCH(Branch.CRAFTING, Lock.ALWAYS, 1, 1, Items.CRAFTING_TABLE, "POCKET_CRAFTING"),
    PICKAXES(Branch.CRAFTING, Lock.ALWAYS, 1, 1, Items.STONE_PICKAXE, "WORKBENCH"),
    AXES(Branch.CRAFTING, Lock.ALWAYS, 1, 1, Items.STONE_AXE, "WORKBENCH"),
    SHOVELS(Branch.CRAFTING, Lock.ALWAYS, 1, 1, Items.STONE_SHOVEL, "WORKBENCH"),
    SWORDS(Branch.CRAFTING, Lock.ALWAYS, 1, 1, Items.STONE_SWORD, "WORKBENCH"),
    SMELTING(Branch.CRAFTING, Lock.ALWAYS, 1, 2, 1, Items.FURNACE, "PICKAXES"),
    ARMORSMITH(Branch.CRAFTING, Lock.ALWAYS, 1, 2, 1, Items.IRON_CHESTPLATE, "WORKBENCH"),
    BUCKET(Branch.CRAFTING, Lock.ALWAYS, 1, 2, 1, Items.BUCKET, "WORKBENCH"),
    BEDS(Branch.CRAFTING, Lock.ALWAYS, 1, 2, 1, Items.WHITE_BED, "WORKBENCH"),
    SHIELD(Branch.CRAFTING, Lock.ALWAYS, 1, 1, Items.SHIELD, "WORKBENCH"),
    MASTER_CRAFTER(Branch.CRAFTING, Lock.KEYSTONE, 3, 1, Items.SMITHING_TABLE),
    // combat
    ATTACK(Branch.COMBAT, Lock.NORMAL_ONLY, 1, 1, Items.WOODEN_SWORD),
    WEAPON_TRAINING(Branch.COMBAT, Lock.ALWAYS, 1, 1, Items.IRON_SWORD),
    CRITS(Branch.COMBAT, Lock.ALWAYS, 1, 1, Items.DIAMOND_SWORD, "WEAPON_TRAINING", "HOP"),
    ARCHERY(Branch.COMBAT, Lock.ALWAYS, 1, 2, 1, Items.BOW),
    SHIELD_BLOCK(Branch.COMBAT, Lock.ALWAYS, 1, 1, Items.SHIELD),
    ARMOR_WEARING(Branch.COMBAT, Lock.NORMAL, 1, 1, Items.GOLDEN_HELMET),
    BLAZE_HUNTER(Branch.COMBAT, Lock.HARD, 2, 1, Items.BLAZE_ROD),
    ENDER_HUNTER(Branch.COMBAT, Lock.HARD, 1, 1, Items.ENDER_PEARL),
    ADVENTURER(Branch.COMBAT, Lock.KEYSTONE, 3, 1, Items.FILLED_MAP),
    // exploration
    GRAVEL_LUCK(Branch.EXPLORATION, Lock.NORMAL, 1, 1, Items.FLINT),
    COORDINATES(Branch.EXPLORATION, Lock.NORMAL, 1, 2, 1, Items.COMPASS),
    ORE_MINING(Branch.EXPLORATION, Lock.HARD, 1, 1, Items.IRON_ORE),
    DEEP_MINING(Branch.EXPLORATION, Lock.HARD, 2, 1, Items.OBSIDIAN, "ORE_MINING"),
    PORTAL_TRAVEL(Branch.EXPLORATION, Lock.ALWAYS, 2, 1, Items.CRYING_OBSIDIAN),
    ENDER_EYE(Branch.EXPLORATION, Lock.ALWAYS, 2, 3, 1, Items.ENDER_EYE, "WORKBENCH"),
    STRONGHOLD_KEY(Branch.EXPLORATION, Lock.ALWAYS, 1, 2, 1, Items.END_PORTAL_FRAME, "ENDER_EYE"),
    PEARL_THROWING(Branch.EXPLORATION, Lock.ALWAYS, 1, 2, 1, Items.ENDER_PEARL),
    LUCKY_EYES(Branch.EXPLORATION, Lock.KEYSTONE, 3, 1, Items.END_CRYSTAL);

    public enum Lock {
        ALWAYS,
        // free on easy
        NORMAL,
        // free on hard too, otherwise you can get stuck with 0 points
        NORMAL_ONLY,
        // only locked on hard
        HARD,
        // needs KEYSTONE_BRANCH_SKILLS other skills from the same branch
        KEYSTONE
    }

    public static final int KEYSTONE_BRANCH_SKILLS = 3;

    public final Branch branch;
    public final Lock lock;
    public final int defaultCost;
    public final int defaultHardCost;
    public final int maxLevel;
    private final Item icon;
    private final String[] prereqNames;
    private Skill[] prereqs;

    Skill(Branch branch, Lock lock, int defaultCost, int maxLevel, Item icon, String... prereqNames) {
        this(branch, lock, defaultCost, defaultCost, maxLevel, icon, prereqNames);
    }

    Skill(Branch branch, Lock lock, int defaultCost, int defaultHardCost, int maxLevel, Item icon, String... prereqNames) {
        this.branch = branch;
        this.lock = lock;
        this.defaultCost = defaultCost;
        this.defaultHardCost = defaultHardCost;
        this.maxLevel = maxLevel;
        this.icon = icon;
        this.prereqNames = prereqNames;
    }

    public Skill[] prereqs() {
        if (prereqs == null) {
            Skill[] p = new Skill[prereqNames.length];
            for (int i = 0; i < p.length; i++) p[i] = valueOf(prereqNames[i]);
            prereqs = p;
        }
        return prereqs;
    }

    public boolean isKeystone() {
        return lock == Lock.KEYSTONE;
    }

    public boolean isLockedOn(Difficulty difficulty) {
        switch (lock) {
            case NORMAL: return difficulty != Difficulty.EASY;
            case NORMAL_ONLY: return difficulty == Difficulty.NORMAL;
            case HARD: return difficulty == Difficulty.HARD;
            default: return true;
        }
    }

    // tab that gives +1 point per advancement with this keystone
    public String bonusTab() {
        switch (this) {
            case FARMERS_WISDOM: return "husbandry";
            case NETHER_SCHOLAR: return "nether";
            case MASTER_CRAFTER: return "story";
            case ADVENTURER: return "adventure";
            default: return null;
        }
    }

    public Item icon() {
        return icon;
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    public String translationKey() {
        return "skilltree.skill." + id();
    }

    public String descriptionKey() {
        return "skilltree.skill." + id() + ".desc";
    }

    public static Skill byId(String id) {
        for (Skill s : values()) if (s.id().equals(id)) return s;
        return null;
    }
}
