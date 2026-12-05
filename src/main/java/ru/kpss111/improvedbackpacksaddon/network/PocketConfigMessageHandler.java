package ru.kpss111.improvedbackpacksaddon.network;

import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.relauncher.Side;

public class PocketConfigMessageHandler implements IMessageHandler<PocketConfigMessage, IMessage> {
    @Override
    public IMessage onMessage(PocketConfigMessage message, MessageContext context) {
        if (context.side == Side.CLIENT) {
            FMLCommonHandler.instance().bus().post(new PocketConfigReceivedEvent(message));
        }
        return null;
    }
}
