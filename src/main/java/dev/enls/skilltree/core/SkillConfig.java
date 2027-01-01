package dev.enls.skilltree.core;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.enls.skilltree.SkillTreeMod;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.advancement.AdvancementFrame;

import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.Map;

public final class SkillConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static volatile SkillConfig active = new SkillConfig();
    // what the server sent us
    private static volatile SkillConfig client = new SkillConfig();

    // easy and normal
    private final EnumMap<Skill, Integer> costs = new EnumMap<>(Skill.class);
    private final EnumMap<Skill, Integer> hardCosts = new EnumMap<>(Skill.class);
    public int taskPoints = 1;
    public int goalPoints = 2;
    public int challengePoints = 3;
    public Difficulty defaultDifficulty = Difficulty.NORMAL;

    public static SkillConfig get() {
        return active;
    }

    public static SkillConfig get(boolean isClient) {
        return isClient ? client : active;
    }

    public int cost(Skill skill, Difficulty difficulty) {
        boolean hard = difficulty == Difficulty.HARD;
        Integer c = (hard ? hardCosts : costs).get(skill);
        return c != null ? c : hard ? skill.defaultHardCost : skill.defaultCost;
    }

    public int pointsFor(AdvancementFrame frame) {
        switch (frame) {
            case GOAL: return goalPoints;
            case CHALLENGE: return challengePoints;
            default: return taskPoints;
        }
    }

    public static void load() {
        Path path = FabricLoader.getInstance().getConfigDir().resolve("skilltree.json");
        SkillConfig cfg = new SkillConfig();
        try {
            if (Files.exists(path)) {
                try (Reader r = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                    JsonObject json = GSON.fromJson(r, JsonObject.class);
                    if (json != null) {
                        if (json.has("taskPoints")) cfg.taskPoints = json.get("taskPoints").getAsInt();
                        if (json.has("goalPoints")) cfg.goalPoints = json.get("goalPoints").getAsInt();
                        if (json.has("challengePoints")) cfg.challengePoints = json.get("challengePoints").getAsInt();
                        if (json.has("defaultDifficulty")) {
                            Difficulty d = Difficulty.byId(json.get("defaultDifficulty").getAsString());
                            if (d != null) cfg.defaultDifficulty = d;
                        }
                        readCosts(json, "costs", cfg.costs);
                        readCosts(json, "hardCosts", cfg.hardCosts);
                    }
                }
            }
            // always rewrite so new skills show up in the file
            JsonObject out = new JsonObject();
            out.addProperty("taskPoints", cfg.taskPoints);
            out.addProperty("goalPoints", cfg.goalPoints);
            out.addProperty("challengePoints", cfg.challengePoints);
            out.addProperty("defaultDifficulty", cfg.defaultDifficulty.id());
            out.add("costs", writeCosts(cfg, Difficulty.NORMAL));
            out.add("hardCosts", writeCosts(cfg, Difficulty.HARD));
            Files.createDirectories(path.getParent());
            try (Writer w = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                GSON.toJson(out, w);
            }
        } catch (Exception e) {
            SkillTreeMod.LOGGER.error("Failed to load config/skilltree.json, using defaults", e);
        }
        active = cfg;
    }

    private static void readCosts(JsonObject json, String key, EnumMap<Skill, Integer> into) {
        if (!json.has(key)) return;
        for (Map.Entry<String, JsonElement> e : json.getAsJsonObject(key).entrySet()) {
            Skill s = Skill.byId(e.getKey());
            if (s != null) into.put(s, Math.max(0, e.getValue().getAsInt()));
            else SkillTreeMod.LOGGER.warn("Unknown skill '{}' in skilltree.json", e.getKey());
        }
    }

    private static JsonObject writeCosts(SkillConfig cfg, Difficulty difficulty) {
        JsonObject o = new JsonObject();
        for (Skill s : Skill.values()) o.addProperty(s.id(), cfg.cost(s, difficulty));
        return o;
    }

    // the server already picked the costs for its difficulty, so use them for both
    public static void applySynced(int[] costsByOrdinal, int taskPoints, int goalPoints, int challengePoints) {
        SkillConfig cfg = new SkillConfig();
        Skill[] all = Skill.values();
        for (int i = 0; i < all.length && i < costsByOrdinal.length; i++) {
            cfg.costs.put(all[i], costsByOrdinal[i]);
            cfg.hardCosts.put(all[i], costsByOrdinal[i]);
        }
        cfg.taskPoints = taskPoints;
        cfg.goalPoints = goalPoints;
        cfg.challengePoints = challengePoints;
        client = cfg;
    }
}
