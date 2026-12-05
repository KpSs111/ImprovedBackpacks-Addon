package ru.kpss111.improvedbackpacksaddon.network;

import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;

public class PocketConfigMessage implements IMessage {
    private int tinyMaximum;
    private int tinySlots;
    private int mediumMaximum;
    private int mediumSlots;
    private int largeMaximum;
    private int largeSlots;

    public PocketConfigMessage() {
    }

    public PocketConfigMessage(int tinyMaximum, int tinySlots,
                               int mediumMaximum, int mediumSlots,
                               int largeMaximum, int largeSlots) {
        this.tinyMaximum = tinyMaximum;
        this.tinySlots = tinySlots;
        this.mediumMaximum = mediumMaximum;
        this.mediumSlots = mediumSlots;
        this.largeMaximum = largeMaximum;
        this.largeSlots = largeSlots;
    }

    @Override
    public void fromBytes(ByteBuf buffer) {
        tinyMaximum = buffer.readInt();
        tinySlots = buffer.readInt();
        mediumMaximum = buffer.readInt();
        mediumSlots = buffer.readInt();
        largeMaximum = buffer.readInt();
        largeSlots = buffer.readInt();
    }

    @Override
    public void toBytes(ByteBuf buffer) {
        buffer.writeInt(tinyMaximum);
        buffer.writeInt(tinySlots);
        buffer.writeInt(mediumMaximum);
        buffer.writeInt(mediumSlots);
        buffer.writeInt(largeMaximum);
        buffer.writeInt(largeSlots);
    }

    public int getTinyMaximum() { return tinyMaximum; }
    public int getTinySlots() { return tinySlots; }
    public int getMediumMaximum() { return mediumMaximum; }
    public int getMediumSlots() { return mediumSlots; }
    public int getLargeMaximum() { return largeMaximum; }
    public int getLargeSlots() { return largeSlots; }
}
