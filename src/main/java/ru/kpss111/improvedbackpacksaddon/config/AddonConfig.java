package ru.kpss111.improvedbackpacksaddon.config;

import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;

import java.io.File;

public final class AddonConfig {
    private static Configuration configuration;

    public static int tinyPocketMaximum = 3;
    public static int tinyPocketSlots = 3;
    public static int mediumPocketMaximum = 3;
    public static int mediumPocketSlots = 6;
    public static int largePocketMaximum = 2;
    public static int largePocketSlots = 9;
    public static boolean hardDurabilitySheers = false;
    public static boolean showLeatherProcessInfo = true;
    public static boolean consumeCauldronWater = false;

    private AddonConfig() {
    }

    public static void load(File file) {
        configuration = new Configuration(file);
        sync();
    }

    public static Configuration getConfiguration() {
        return configuration;
    }

    /** Reloads the values after the Forge configuration GUI saves the file. */
    public static void sync() {
        if (configuration == null) return;

        configuration.getCategory("pockets").setComment("Настройки вместимости карманов рюкзака.");
        tinyPocketMaximum = read("pockets", "tinyPocketMaximum", 3,
                "Максимальное число малых карманов на одном рюкзаке.");
        tinyPocketSlots = readPocketSlots("pockets", "tinyPocketSlotsPerPocket",
                "tinyPocketSlots", 3, "Сколько слотов добавляет один малый карман.");

        mediumPocketMaximum = read("pockets", "mediumPocketMaximum", 3,
                "Максимальное число средних карманов на одном рюкзаке.");
        mediumPocketSlots = readPocketSlots("pockets", "mediumPocketSlotsPerPocket",
                "mediumPocketSlots", 6, "Сколько слотов добавляет один средний карман.");

        largePocketMaximum = read("pockets", "largePocketMaximum", 2,
                "Максимальное число больших карманов на одном рюкзаке.");
        largePocketSlots = readPocketSlots("pockets", "largePocketSlotsPerPocket",
                "largePocketSlots", 9, "Сколько слотов добавляет один большой карман.");

        configuration.getCategory("sewing").setComment("Настройки швейного стола.");
        hardDurabilitySheers = readBoolean("sewing", "harddurabilityshears",
                "harddurabilitysheers", false,
                "Если включено, расход прочности ножниц равен количеству использованных материалов; "
                        + "при пришивании кармана — количеству добавляемых им слотов.");

        configuration.getCategory("jei").setComment("Настройки подсказок JEI.");
        showLeatherProcessInfo = readBoolean("jei", "showLeatherProcessInfo",
                "showLeatherProcessInfo", true,
                "Показывать в JEI сведения об обработке сырой, очищенной, вымытой и дублёной кожи.");

        configuration.getCategory("cauldron").setComment("Настройки расхода воды в котле.");
        consumeCauldronWater = readBoolean("cauldron", "consumeCauldronWater",
                "consumeCauldronWater", false,
                "Если включено, каждый успешный этап обработки кожи расходует один уровень воды котла. "
                        + "По умолчанию вода сохраняется для последующих обработок.");

        if (configuration.hasChanged()) configuration.save();
    }

    /**
     * Migrates the old keys. Legacy values of 9 for small/medium pockets are
     * replaced with the corrected defaults; other custom values are preserved.
     */
    private static int readPocketSlots(String category, String key, String legacyKey,
                                       int fallback, String comment) {
        int migratedDefault = fallback;
        if (!configuration.hasKey(category, key) && configuration.hasKey(category, legacyKey)) {
            int legacyValue = configuration.get(category, legacyKey, fallback).getInt();
            migratedDefault = legacyValue == 9 && fallback != 9 ? fallback : legacyValue;
            configuration.getCategory(category).remove(legacyKey);
        }
        return read(category, key, migratedDefault, comment);
    }

    private static boolean readBoolean(String category, String key, String legacyKey,
                                       boolean fallback, String comment) {
        if (!configuration.hasKey(category, key) && configuration.hasKey(category, legacyKey)) {
            fallback = configuration.get(category, legacyKey, fallback).getBoolean(fallback);
            configuration.getCategory(category).remove(legacyKey);
        }
        Property property = configuration.get(category, key, fallback, comment);
        return property.getBoolean(fallback);
    }

    private static int read(String category, String key, int fallback, String comment) {
        Property property = configuration.get(category, key, fallback, comment);
        property.setMinValue(0);
        property.setMaxValue(9);
        return Math.max(0, Math.min(9, property.getInt()));
    }
}
