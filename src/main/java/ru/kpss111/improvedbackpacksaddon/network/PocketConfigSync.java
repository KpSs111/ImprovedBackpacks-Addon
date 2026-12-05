package ru.kpss111.improvedbackpacksaddon.network;

import ru.kpss111.improvedbackpacksaddon.config.AddonConfig;
import ru.kpss111.improvedbackpacksaddon.pocket.PocketKind;

public final class PocketConfigSync {
    private static volatile int[] serverValues;

    private PocketConfigSync() {
    }

    public static void applyServerValues(PocketConfigMessage message) {
        serverValues = new int[]{
                clamp(message.getTinyMaximum()), clamp(message.getTinySlots()),
                clamp(message.getMediumMaximum()), clamp(message.getMediumSlots()),
                clamp(message.getLargeMaximum()), clamp(message.getLargeSlots())
        };
    }

    public static void clearServerValues() {
        serverValues = null;
    }

    public static int getMaximum(PocketKind kind) {
        int[] values = serverValues;
        if (values == null) {
            switch (kind) {
                case TINY: return AddonConfig.tinyPocketMaximum;
                case MEDIUM: return AddonConfig.mediumPocketMaximum;
                case LARGE: return AddonConfig.largePocketMaximum;
                default: return 0;
            }
        }
        switch (kind) {
            case TINY: return values[0];
            case MEDIUM: return values[2];
            case LARGE: return values[4];
            default: return 0;
        }
    }

    public static int getSlotsPerPocket(PocketKind kind) {
        int[] values = serverValues;
        if (values == null) {
            switch (kind) {
                case TINY: return AddonConfig.tinyPocketSlots;
                case MEDIUM: return AddonConfig.mediumPocketSlots;
                case LARGE: return AddonConfig.largePocketSlots;
                default: return kind.getDefaultSlots();
            }
        }
        switch (kind) {
            case TINY: return values[1];
            case MEDIUM: return values[3];
            case LARGE: return values[5];
            default: return kind.getDefaultSlots();
        }
    }

    private static int clamp(int value) {
        return Math.max(0, Math.min(9, value));
    }
}
