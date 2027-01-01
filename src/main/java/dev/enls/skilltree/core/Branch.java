package dev.enls.skilltree.core;

import java.util.Locale;

public enum Branch {
    BODY, MOVEMENT, HANDS, CRAFTING, COMBAT, EXPLORATION;

    public String translationKey() {
        return "skilltree.branch." + name().toLowerCase(Locale.ROOT);
    }
}
