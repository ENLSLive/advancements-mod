package dev.enls.skilltree.core;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.PersistentState;
import net.minecraft.world.PersistentStateManager;

// saved per world in data/skilltree.dat
public final class WorldSettings {
    private static volatile Settings server = new Settings(Difficulty.NORMAL);
    private static volatile Settings client = new Settings(Difficulty.NORMAL);
    // picked on the create world screen, used once when the world starts
    private static volatile Settings pendingNewWorld;

    private WorldSettings() {}

    public static final class Settings {
        public final Difficulty difficulty;

        public Settings(Difficulty difficulty) {
            this.difficulty = difficulty;
        }
    }

    public static Settings server() { return server; }
    public static Settings client() { return client; }
    public static Settings get(boolean isClient) { return isClient ? client : server; }

    public static void setClient(Settings settings) { client = settings; }

    public static void setPendingNewWorld(Settings settings) { pendingNewWorld = settings; }

    public static void onServerStarted(MinecraftServer mcServer) {
        PersistentStateManager manager = mcServer.getOverworld().getPersistentStateManager();
        State state = manager.get(State::new, State.KEY);
        if (state == null) {
            Settings initial = pendingNewWorld != null ? pendingNewWorld
                    : new Settings(SkillConfig.get().defaultDifficulty);
            state = new State();
            state.settings = initial;
            state.markDirty();
            manager.set(state);
        }
        pendingNewWorld = null;
        server = state.settings;
    }

    public static void change(MinecraftServer mcServer, Settings settings) {
        State state = mcServer.getOverworld().getPersistentStateManager().getOrCreate(State::new, State.KEY);
        state.settings = settings;
        state.markDirty();
        server = settings;
    }

    public static final class State extends PersistentState {
        static final String KEY = "skilltree";
        Settings settings = new Settings(Difficulty.NORMAL);

        public State() {
            super(KEY);
        }

        @Override
        public void fromTag(CompoundTag tag) {
            Difficulty d = Difficulty.byId(tag.getString("Difficulty"));
            settings = new Settings(d != null ? d : Difficulty.NORMAL);
        }

        @Override
        public CompoundTag toTag(CompoundTag tag) {
            tag.putString("Difficulty", settings.difficulty.id());
            return tag;
        }
    }
}
