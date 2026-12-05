package ru.kpss111.improvedbackpacksaddon.config;

import net.minecraftforge.fml.client.event.ConfigChangedEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import ru.kpss111.improvedbackpacksaddon.ImprovedBackpacksAddon;

@SideOnly(Side.CLIENT)
public final class AddonConfigChangedHandler {
    @SubscribeEvent
    public void onConfigChanged(ConfigChangedEvent.OnConfigChangedEvent event) {
        if (ImprovedBackpacksAddon.MODID.equals(event.getModID())) {
            // GuiConfig writes the file before posting this event. Reload the static
            // values immediately so the next backpack open uses the new capacity.
            AddonConfig.sync();
        }
    }
}
