package ru.kpss111.improvedbackpacksaddon.client;

import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.network.FMLNetworkEvent;
import ru.kpss111.improvedbackpacksaddon.network.PocketConfigMessage;
import ru.kpss111.improvedbackpacksaddon.network.PocketConfigReceivedEvent;
import ru.kpss111.improvedbackpacksaddon.network.PocketConfigSync;
import ru.kpss111.improvedbackpacksaddon.pocket.PocketData;

public class ClientPocketConfigEvents {
    @SubscribeEvent
    public void onPocketConfigReceived(final PocketConfigReceivedEvent event) {
        Minecraft.getMinecraft().addScheduledTask(new Runnable() {
            @Override
            public void run() {
                PocketConfigMessage message = event.getMessage();
                PocketConfigSync.applyServerValues(message);
                if (Minecraft.getMinecraft().world != null) {
                    PocketData.refreshLoadedPlacedBackpacks(Minecraft.getMinecraft().world);
                }
            }
        });
    }

    @SubscribeEvent
    public void onDisconnect(FMLNetworkEvent.ClientDisconnectionFromServerEvent event) {
        Minecraft.getMinecraft().addScheduledTask(new Runnable() {
            @Override
            public void run() {
                PocketConfigSync.clearServerValues();
            }
        });
    }
}
