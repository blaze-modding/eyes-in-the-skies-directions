package com.blazecake.greg_test.satellite;

import com.blazecake.greg_test.MyMod;
import com.blazecake.greg_test.launch.SatelliteOrbitData;
import com.blazecake.greg_test.network.SatelliteLinkRequestMessage;
import com.blazecake.greg_test.network.SatelliteLinkStatusMessage;
import com.blazecake.greg_test.network.SatelliteNetwork;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.World;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

/** Handles dish-to-satellite link requests on the server thread. */
public class SatelliteLinkManager {

    public static final SatelliteLinkManager INSTANCE = new SatelliteLinkManager();

    private final Queue<Runnable> queue = new ConcurrentLinkedQueue<Runnable>();

    private SatelliteLinkManager() {}

    public void queue(final EntityPlayerMP player, final SatelliteLinkRequestMessage message) {
        queue.add(new Runnable() {

            @Override
            public void run() {
                handle(player, message);
            }
        });
    }

    /** Called once per server tick from the mission manager. */
    public void process() {
        Runnable task;
        while ((task = queue.poll()) != null) {
            task.run();
        }
    }

    private void handle(EntityPlayerMP player, SatelliteLinkRequestMessage m) {
        World world = player.worldObj;

        if (world.getBlock(m.controllerX, m.controllerY, m.controllerZ) != MyMod.gregTestBlock) return;

        double dx = player.posX - (m.controllerX + 0.5);
        double dy = player.posY - (m.controllerY + 0.5);
        double dz = player.posZ - (m.controllerZ + 0.5);
        if (dx * dx + dy * dy + dz * dz > 64.0) return;

        SatelliteOrbitData data = SatelliteOrbitData.get(world);
        int dim = world.provider.dimensionId;
        String note = "";

        switch (m.action) {
            case SatelliteLinkRequestMessage.CONNECT: {
                String id = SatelliteId.normalize(m.id);
                if (!SatelliteId.isValid(id)) {
                    note = "That is not a valid ID (format ####-####-####-#####).";
                } else if (!data.exists(id)) {
                    note = "No satellite with that ID is in orbit.";
                } else if (data.getDimension(id) != dim) {
                    note = "That satellite is over a different dimension.";
                } else {
                    data.link(dim, m.controllerX, m.controllerY, m.controllerZ, id);
                    note = "Connected.";
                }
                break;
            }
            case SatelliteLinkRequestMessage.DISCONNECT:
                data.unlink(dim, m.controllerX, m.controllerY, m.controllerZ);
                note = "Disconnected.";
                break;

            case SatelliteLinkRequestMessage.MOVE: {
                String id = data.getLink(dim, m.controllerX, m.controllerY, m.controllerZ);
                if (id == null) {
                    note = "Not connected to a satellite.";
                } else {
                    data.setLocation(id, m.targetX, m.targetZ);
                    note = "Satellite moved to " + m.targetX + ", " + m.targetZ + ".";
                }
                break;
            }
            default:
                break;
        }

        String linked = data.getLink(dim, m.controllerX, m.controllerY, m.controllerZ);
        SatelliteNetwork.CHANNEL.sendTo(
            new SatelliteLinkStatusMessage(
                linked != null,
                linked == null ? "" : linked,
                linked == null ? 0 : data.getX(linked),
                linked == null ? 0 : data.getZ(linked),
                note),
            player);
    }
}
