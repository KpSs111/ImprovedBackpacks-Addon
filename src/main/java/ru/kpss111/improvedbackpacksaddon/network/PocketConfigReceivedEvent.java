package ru.kpss111.improvedbackpacksaddon.network;

import net.minecraftforge.fml.common.eventhandler.Event;

public class PocketConfigReceivedEvent extends Event {
    private final PocketConfigMessage message;

    public PocketConfigReceivedEvent(PocketConfigMessage message) {
        this.message = message;
    }

    public PocketConfigMessage getMessage() {
        return message;
    }
}
