package ru.kpss111.improvedbackpacksaddon.config;

import net.minecraftforge.fml.client.event.ConfigChangedEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import ru.kpss111.improvedbackpacksaddon.gui.OriginalModConfigGui;

@SideOnly(Side.CLIENT)
public final class OriginalConfigChangedHandler {
    @SubscribeEvent
    public void onConfigChanged(ConfigChangedEvent.OnConfigChangedEvent event) {
        if ("improvedbackpacks".equals(event.getModID())) {
            OriginalModConfigGui.syncOriginalConfiguration();
        }
    }
}
