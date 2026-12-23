package com.blazecake.greg_test.network;

import net.minecraft.entity.player.EntityPlayerMP;

import com.blazecake.greg_test.satellite.SatelliteMissionManager;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

public class SatelliteScanRequestMessage implements IMessage {

    private int controllerX;
    private int controllerY;
    private int controllerZ;
    private int targetX;
    private int targetZ;

    public SatelliteScanRequestMessage() {}

    public SatelliteScanRequestMessage(int controllerX, int controllerY, int controllerZ, int targetX, int targetZ) {
        this.controllerX = controllerX;
        this.controllerY = controllerY;
        this.controllerZ = controllerZ;
        this.targetX = targetX;
        this.targetZ = targetZ;
    }

    @Override
    public void fromBytes(ByteBuf buffer) {
        controllerX = buffer.readInt();
        controllerY = buffer.readInt();
        controllerZ = buffer.readInt();
        targetX = buffer.readInt();
        targetZ = buffer.readInt();
    }

    @Override
    public void toBytes(ByteBuf buffer) {
        buffer.writeInt(controllerX);
        buffer.writeInt(controllerY);
        buffer.writeInt(controllerZ);
        buffer.writeInt(targetX);
        buffer.writeInt(targetZ);
    }

    public static class Handler implements IMessageHandler<SatelliteScanRequestMessage, IMessage> {

        @Override
        public IMessage onMessage(SatelliteScanRequestMessage message, MessageContext context) {
            EntityPlayerMP player = context.getServerHandler().playerEntity;

            SatelliteMissionManager.INSTANCE.queueScanRequest(
                player,
                message.controllerX,
                message.controllerY,
                message.controllerZ,
                message.targetX,
                message.targetZ);

            return null;
        }
    }
}
