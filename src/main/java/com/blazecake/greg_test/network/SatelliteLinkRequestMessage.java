package com.blazecake.greg_test.network;

import net.minecraft.entity.player.EntityPlayerMP;

import com.blazecake.greg_test.satellite.SatelliteLinkManager;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** Client to server: ask about, connect, disconnect or move the satellite linked to a dish. */
public class SatelliteLinkRequestMessage implements IMessage {

    public static final int QUERY = 0;
    public static final int CONNECT = 1;
    public static final int DISCONNECT = 2;
    public static final int MOVE = 3;

    public int action;
    public int controllerX;
    public int controllerY;
    public int controllerZ;
    public String id = "";
    public int targetX;
    public int targetZ;

    public SatelliteLinkRequestMessage() {}

    public SatelliteLinkRequestMessage(int action, int x, int y, int z, String id, int targetX, int targetZ) {
        this.action = action;
        this.controllerX = x;
        this.controllerY = y;
        this.controllerZ = z;
        this.id = id;
        this.targetX = targetX;
        this.targetZ = targetZ;
    }

    @Override
    public void fromBytes(ByteBuf buffer) {
        action = buffer.readInt();
        controllerX = buffer.readInt();
        controllerY = buffer.readInt();
        controllerZ = buffer.readInt();
        id = ByteBufUtils.readUTF8String(buffer);
        targetX = buffer.readInt();
        targetZ = buffer.readInt();
    }

    @Override
    public void toBytes(ByteBuf buffer) {
        buffer.writeInt(action);
        buffer.writeInt(controllerX);
        buffer.writeInt(controllerY);
        buffer.writeInt(controllerZ);
        ByteBufUtils.writeUTF8String(buffer, id);
        buffer.writeInt(targetX);
        buffer.writeInt(targetZ);
    }

    public static class Handler implements IMessageHandler<SatelliteLinkRequestMessage, IMessage> {

        @Override
        public IMessage onMessage(SatelliteLinkRequestMessage message, MessageContext context) {
            EntityPlayerMP player = context.getServerHandler().playerEntity;
            // Handled on the server thread, not the network thread.
            SatelliteLinkManager.INSTANCE.queue(player, message);
            return null;
        }
    }
}
