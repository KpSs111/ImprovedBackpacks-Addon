package ru.kpss111.improvedbackpacksaddon.pocket;

import java.lang.reflect.Field;

/** Disables the old progression in memory and leaves the original mod configuration untouched. */
public final class LegacyUpgradeRemover {
    private LegacyUpgradeRemover() {
    }

    public static void removeOldTierSystem() {
        try {
            Class<?> configClass = Class.forName("ru.poopycoders.improvedbackpacks.init.ModConfig");
            Field maxTierField = configClass.getField("maxBackpackTier");
            maxTierField.setInt(null, 0);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Could not disable the original backpack tier progression", exception);
        }
    }
}
