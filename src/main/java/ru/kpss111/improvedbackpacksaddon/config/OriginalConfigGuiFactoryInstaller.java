package ru.kpss111.improvedbackpacksaddon.config;

import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.ModContainer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * The original mod does not declare a GUI factory. Attach the add-on's
 * adapter to the original FML descriptor so Forge's Mods -> Config button
 * opens that mod's own Configuration instance.
 */
public final class OriginalConfigGuiFactoryInstaller {
    private static final Logger LOGGER = LogManager.getLogger("ImprovedBackpacks-Addon");
    private static final String ORIGINAL_MODID = "improvedbackpacks";
    private static final String FACTORY_CLASS =
            "ru.kpss111.improvedbackpacksaddon.gui.OriginalModGuiFactory";

    private OriginalConfigGuiFactoryInstaller() {
    }

    public static void install() {
        ModContainer original = Loader.instance().getIndexedModList().get(ORIGINAL_MODID);
        if (original == null) {
            LOGGER.warn("Cannot register the original Improved Backpacks config GUI: mod container not found");
            return;
        }

        String currentFactory = original.getGuiClassName();
        if (currentFactory != null && !currentFactory.trim().isEmpty()) {
            LOGGER.info("Original Improved Backpacks already provides a config GUI; leaving it unchanged");
            return;
        }

        try {
            Field descriptorField = findDescriptorField(original.getClass());
            descriptorField.setAccessible(true);
            Object value = descriptorField.get(original);
            if (!(value instanceof Map)) {
                throw new IllegalStateException("FML mod descriptor is not a map");
            }

            @SuppressWarnings("unchecked")
            Map<String, Object> descriptor = (Map<String, Object>) value;
            descriptor.put("guiFactory", FACTORY_CLASS);

            if (!FACTORY_CLASS.equals(original.getGuiClassName())) {
                throw new IllegalStateException("Forge did not accept the original mod GUI factory");
            }
            LOGGER.info("Registered original Improved Backpacks config GUI in the Mods list");
        } catch (ReflectiveOperationException | RuntimeException exception) {
            LOGGER.error("Could not register the original Improved Backpacks config GUI", exception);
        }
    }

    private static Field findDescriptorField(Class<?> type) throws NoSuchFieldException {
        Class<?> current = type;
        while (current != null) {
            try {
                return current.getDeclaredField("descriptor");
            } catch (NoSuchFieldException ignored) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException("descriptor");
    }
}
