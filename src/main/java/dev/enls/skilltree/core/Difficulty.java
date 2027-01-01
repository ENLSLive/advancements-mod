package dev.enls.skilltree.core;

import java.util.Locale;

public enum Difficulty {
    EASY,
    NORMAL,
    HARD;

    public int startPoints() {
        return this == HARD ? 0 : 1;
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    public String translationKey() {
        return "skilltree.difficulty." + id();
    }

    public Difficulty next() {
        return values()[(ordinal() + 1) % values().length];
    }

    public static Difficulty byId(String id) {
        for (Difficulty d : values()) if (d.id().equalsIgnoreCase(id)) return d;
        return null;
    }
}
