package ru.kpss111.improvedbackpacksaddon.pocket;

public enum PocketKind {
    TINY("tiny_pockets", "tinyPocketMaximum", 3),
    MEDIUM("medium_pockets", "mediumPocketMaximum", 6),
    LARGE("large_pockets", "largePocketMaximum", 9);

    private final String nbtKey;
    private final String translationKey;
    private final int defaultSlots;

    PocketKind(String nbtKey, String translationKey, int defaultSlots) {
        this.nbtKey = nbtKey;
        this.translationKey = translationKey;
        this.defaultSlots = defaultSlots;
    }

    public String getNbtKey() {
        return nbtKey;
    }

    public String getTranslationKey() {
        return translationKey;
    }

    public int getDefaultSlots() {
        return defaultSlots;
    }
}
