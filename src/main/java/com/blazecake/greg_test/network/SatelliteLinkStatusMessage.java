package com.blazecake.greg_test.network;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** Server to client: whether the dish is connected, to which satellite, and where it points. */
public class SatelliteLinkStatusMessage implements IMessage {

    // Latest state received by this client; the GUI reads these.
    public static volatile boolean connected;
    public static volatile String linkedId = "";
    public static volatile int locationX;
    public static volatile int locationZ;
    public static volatile String note = "";
    public static volatile int stamp;

    public static void reset() {
        connected = false;
        linkedId = "";
        note = "";
        stamp++;
    }

    private boolean msgConnected;
    private String msgId = "";
    private int msgX;
    private int msgZ;
    private String msgNote = "";

    public SatelliteLinkStatusMessage() {}

    public SatelliteLinkStatusMessage(boolean connected, String id, int x, int z, String note) {
        this.msgConnected = connected;
        this.msgId = id;
        this.msgX = x;
        this.msgZ = z;
        this.msgNote = note;
    }

    @Override
    public void fromBytes(ByteBuf buffer) {
        msgConnected = buffer.readBoolean();
        msgId = ByteBufUtils.readUTF8String(buffer);
        msgX = buffer.readInt();
        msgZ = buffer.readInt();
        msgNote = ByteBufUtils.readUTF8String(buffer);
    }

    @Override
    public void toBytes(ByteBuf buffer) {
        buffer.writeBoolean(msgConnected);
        ByteBufUtils.writeUTF8String(buffer, msgId);
        buffer.writeInt(msgX);
        buffer.writeInt(msgZ);
        ByteBufUtils.writeUTF8String(buffer, msgNote);
    }

    public static class Handler implements IMessageHandler<SatelliteLinkStatusMessage, IMessage> {

        @Override
        public IMessage onMessage(SatelliteLinkStatusMessage message, MessageContext context) {
            connected = message.msgConnected;
            linkedId = message.msgId;
            locationX = message.msgX;
            locationZ = message.msgZ;
            note = message.msgNote;
            stamp++;
            return null;
        }
    }
}
