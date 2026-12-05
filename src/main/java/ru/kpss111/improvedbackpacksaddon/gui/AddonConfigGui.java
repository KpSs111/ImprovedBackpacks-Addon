package ru.kpss111.improvedbackpacksaddon.gui;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import net.minecraftforge.common.config.ConfigElement;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.fml.client.config.GuiConfig;
import net.minecraftforge.fml.client.config.IConfigElement;
import ru.kpss111.improvedbackpacksaddon.ImprovedBackpacksAddon;
import ru.kpss111.improvedbackpacksaddon.config.AddonConfig;

import java.util.ArrayList;
import java.util.List;

public final class AddonConfigGui {
    private AddonConfigGui() {
    }

    public static GuiScreen create(GuiScreen parent) {
        Configuration configuration = AddonConfig.getConfiguration();
        if (configuration == null) {
            return parent;
        }

        List<IConfigElement> elements = new ArrayList<IConfigElement>();
        elements.addAll(new ConfigElement(configuration.getCategory("pockets")).getChildElements());
        elements.addAll(new ConfigElement(configuration.getCategory("sewing")).getChildElements());
        elements.addAll(new ConfigElement(configuration.getCategory("cauldron")).getChildElements());
        elements.addAll(new ConfigElement(configuration.getCategory("jei")).getChildElements());
        return new GuiConfig(parent, elements, ImprovedBackpacksAddon.MODID,
                false, false, I18n.format("gui.improvedbackpacks_addon.config"));
    }
}
