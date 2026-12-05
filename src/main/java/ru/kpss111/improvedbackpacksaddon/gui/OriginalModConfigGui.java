package ru.kpss111.improvedbackpacksaddon.gui;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import net.minecraftforge.common.config.ConfigElement;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.fml.client.config.GuiConfig;
import net.minecraftforge.fml.client.config.IConfigElement;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

/**
 * Opens the original Improved Backpacks configuration object directly.
 * No original settings are copied into the add-on configuration file.
 */
public final class OriginalModConfigGui {
    private static final String ORIGINAL_CONFIG_CLASS =
            "ru.poopycoders.improvedbackpacks.init.ModConfig";
    private static final String ORIGINAL_MODID = "improvedbackpacks";

    private OriginalModConfigGui() {
    }

    public static GuiScreen create(GuiScreen parent) {
        Configuration configuration = findOriginalConfiguration();
        if (configuration == null) {
            return createMissingConfigScreen(parent);
        }

        List<IConfigElement> elements = new ArrayList<IConfigElement>();
        for (String category : configuration.getCategoryNames()) {
            elements.add(new ConfigElement(configuration.getCategory(category)));
        }
        if (elements.isEmpty()) {
            return createMissingConfigScreen(parent);
        }

        return new GuiConfig(parent, elements, ORIGINAL_MODID, false, false,
                I18n.format("gui.improvedbackpacks_addon.original_config"));
    }

    /** Called after GuiConfig saves the original mod's own configuration file. */
    public static void syncOriginalConfiguration() {
        try {
            Class<?> configClass = Class.forName(ORIGINAL_CONFIG_CLASS);
            for (Method method : configClass.getDeclaredMethods()) {
                if ("syncConfig".equals(method.getName())
                        && method.getParameterTypes().length == 0
                        && Modifier.isStatic(method.getModifiers())) {
                    method.setAccessible(true);
                    method.invoke(null);
                    return;
                }
            }
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Could not reload Improved Backpacks configuration", exception);
        }
    }

    private static Configuration findOriginalConfiguration() {
        try {
            Class<?> configClass = Class.forName(ORIGINAL_CONFIG_CLASS);
            for (Field field : configClass.getDeclaredFields()) {
                if (!Modifier.isStatic(field.getModifiers())
                        || !Configuration.class.isAssignableFrom(field.getType())) {
                    continue;
                }
                field.setAccessible(true);
                Object value = field.get(null);
                if (value instanceof Configuration) {
                    return (Configuration) value;
                }
            }

            for (Method method : configClass.getDeclaredMethods()) {
                if (!Modifier.isStatic(method.getModifiers())
                        || method.getParameterTypes().length != 0
                        || !Configuration.class.isAssignableFrom(method.getReturnType())) {
                    continue;
                }
                method.setAccessible(true);
                Object value = method.invoke(null);
                if (value instanceof Configuration) {
                    return (Configuration) value;
                }
            }
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Could not access Improved Backpacks configuration", exception);
        }
        return null;
    }

    private static GuiScreen createMissingConfigScreen(final GuiScreen parent) {
        return new GuiScreen() {
            @Override
            public void initGui() {
                buttonList.clear();
                buttonList.add(new GuiButton(0, width / 2 - 100, height / 2 + 22,
                        200, 20, I18n.format("gui.done")));
            }

            @Override
            protected void actionPerformed(GuiButton button) {
                if (button.id == 0) {
                    mc.displayGuiScreen(parent);
                }
            }

            @Override
            public void drawScreen(int mouseX, int mouseY, float partialTicks) {
                drawDefaultBackground();
                drawCenteredString(fontRenderer,
                        I18n.format("gui.improvedbackpacks_addon.original_config_missing"),
                        width / 2, height / 2 - 8, 0xFFFFFF);
                super.drawScreen(mouseX, mouseY, partialTicks);
            }
        };
    }
}
