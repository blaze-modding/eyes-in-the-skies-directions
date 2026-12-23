package com.blazecake.greg_test.network;

import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.relauncher.Side;

public class SatelliteNetwork {

    public static final SimpleNetworkWrapper CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel("greg_test");

    public static void registerMessages() {

        // Client-to-server scan request
        CHANNEL.registerMessage(
            SatelliteScanRequestMessage.Handler.class,
            SatelliteScanRequestMessage.class,
            0,
            Side.SERVER);

        // Server-to-client scan data
        CHANNEL.registerMessage(SatelliteScanDataMessage.Handler.class, SatelliteScanDataMessage.class, 1, Side.CLIENT);

        // Client-to-server: connect, disconnect, query or move the satellite
        CHANNEL.registerMessage(
            SatelliteLinkRequestMessage.Handler.class,
            SatelliteLinkRequestMessage.class,
            2,
            Side.SERVER);

        // Server-to-client: link status
        CHANNEL.registerMessage(
            SatelliteLinkStatusMessage.Handler.class,
            SatelliteLinkStatusMessage.class,
            3,
            Side.CLIENT);
    }

    private SatelliteNetwork() {}
}
