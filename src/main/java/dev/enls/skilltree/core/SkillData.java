package dev.enls.skilltree.core;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;

import java.util.EnumMap;
import java.util.Map;

// only what was bought. use Skills to check if something is actually unlocked
public class SkillData {
    private int points;
    private int earned;
    private final EnumMap<Skill, Integer> levels = new EnumMap<>(Skill.class);
    private boolean initialized;

    // needs a sync packet
    public transient boolean dirty = true;
    public transient long lastHintTime = Long.MIN_VALUE;
    public transient Skill lastHintSkill;

    public int points() { return points; }
    public int earned() { return earned; }
    public boolean initialized() { return initialized; }
    public int level(Skill skill) { Integer l = levels.get(skill); return l == null ? 0 : l; }
    public boolean has(Skill skill) { return level(skill) > 0; }
    public EnumMap<Skill, Integer> levels() { return levels.clone(); }
    public boolean isEmpty() { return points == 0 && earned == 0 && levels.isEmpty(); }

    public void markInitialized() {
        initialized = true;
        dirty = true;
    }

    public void addPoints(int amount) {
        points += amount;
        if (amount > 0) earned += amount;
        if (points < 0) points = 0;
        dirty = true;
    }

    public void spend(int amount) {
        points = Math.max(0, points - amount);
        dirty = true;
    }

    public void unlock(Skill skill) {
        levels.put(skill, Math.min(skill.maxLevel, level(skill) + 1));
        dirty = true;
    }

    public void setLevel(Skill skill, int level) {
        if (level <= 0) levels.remove(skill);
        else levels.put(skill, Math.min(skill.maxLevel, level));
        dirty = true;
    }

    public void reset() {
        points = 0;
        earned = 0;
        levels.clear();
        dirty = true;
    }

    public void set(int points, int earned, Map<Skill, Integer> newLevels) {
        this.points = points;
        this.earned = earned;
        levels.clear();
        levels.putAll(newLevels);
        dirty = true;
    }

    public void copyFrom(SkillData other) {
        set(other.points, other.earned, other.levels);
        initialized = other.initialized;
    }

    public CompoundTag toTag() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("Points", points);
        tag.putInt("Earned", earned);
        tag.putBoolean("Initialized", initialized);
        CompoundTag lv = new CompoundTag();
        for (Map.Entry<Skill, Integer> e : levels.entrySet()) lv.putInt(e.getKey().id(), e.getValue());
        tag.put("Levels", lv);
        return tag;
    }

    public void fromTag(CompoundTag tag) {
        points = tag.getInt("Points");
        earned = tag.getInt("Earned");
        initialized = tag.getBoolean("Initialized");
        levels.clear();
        CompoundTag lv = tag.getCompound("Levels");
        for (String key : lv.getKeys()) {
            Skill s = Skill.byId(key);
            if (s != null) setLevel(s, lv.getInt(key));
        }
        // v0.1 saves only had a list of ids
        if (tag.contains("Unlocked", 9)) {
            ListTag list = tag.getList("Unlocked", 8);
            for (int i = 0; i < list.size(); i++) {
                Skill s = Skill.byId(list.getString(i));
                if (s != null) setLevel(s, 1);
            }
            initialized = true;
        }
        dirty = true;
    }
}
