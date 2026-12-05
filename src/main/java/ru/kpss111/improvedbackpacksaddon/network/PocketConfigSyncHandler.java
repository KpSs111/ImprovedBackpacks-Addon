package ru.kpss111.improvedbackpacksaddon.network;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import ru.kpss111.improvedbackpacksaddon.ImprovedBackpacksAddon;
import ru.kpss111.improvedbackpacksaddon.config.AddonConfig;

public class PocketConfigSyncHandler {
    @SubscribeEvent
    public void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.player instanceof EntityPlayerMP)) return;

        PocketConfigMessage message = new PocketConfigMessage(
                AddonConfig.tinyPocketMaximum, AddonConfig.tinyPocketSlots,
                AddonConfig.mediumPocketMaximum, AddonConfig.mediumPocketSlots,
                AddonConfig.largePocketMaximum, AddonConfig.largePocketSlots);
        ImprovedBackpacksAddon.NETWORK.sendTo(message, (EntityPlayerMP) event.player);
    }
}
