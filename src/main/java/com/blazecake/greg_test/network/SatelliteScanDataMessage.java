package com.blazecake.greg_test.network;

import java.io.IOException;

import net.minecraft.client.Minecraft;

import com.blazecake.greg_test.satellite.SatelliteScanData;
import com.blazecake.greg_test.satellite.SatelliteScanStorage;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;

public class SatelliteScanDataMessage implements IMessage {

    private static final int MAX_DATA_SIZE = 8 * 1024 * 1024;

    private byte[] compressedData;

    private static volatile SatelliteScanData latestScanData;

    public SatelliteScanDataMessage() {}

    public SatelliteScanDataMessage(SatelliteScanData data) {

        try {
            compressedData = SatelliteScanStorage.toBytes(data);
        } catch (IOException exception) {
            throw new IllegalArgumentException("Could not serialize satellite scan", exception);
        }
    }

    @Override
    public void fromBytes(ByteBuf buffer) {

        int length = buffer.readInt();

        if (length <= 0 || length > MAX_DATA_SIZE || length > buffer.readableBytes()) {
            throw new IllegalArgumentException("Invalid satellite scan packet size");
        }

        compressedData = new byte[length];

        buffer.readBytes(compressedData);
    }

    @Override
    public void toBytes(ByteBuf buffer) {

        if (compressedData == null || compressedData.length > MAX_DATA_SIZE) {
            throw new IllegalArgumentException("Invalid satellite scan data");
        }

        buffer.writeInt(compressedData.length);
        buffer.writeBytes(compressedData);
    }

    public static SatelliteScanData getLatestScanData() {
        return latestScanData;
    }

    @SideOnly(Side.CLIENT)
    public static class Handler implements IMessageHandler<SatelliteScanDataMessage, IMessage> {

        @Override
        public IMessage onMessage(final SatelliteScanDataMessage message, MessageContext context) {

            Minecraft.getMinecraft()
                .func_152344_a(new Runnable() {

                    @Override
                    public void run() {

                        try {
                            latestScanData = SatelliteScanStorage.fromBytes(message.compressedData);

                        } catch (IOException exception) {
                            exception.printStackTrace();
                        }
                    }
                });

            return null;
        }
    }
}
