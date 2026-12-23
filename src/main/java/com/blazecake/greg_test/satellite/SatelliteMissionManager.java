package com.blazecake.greg_test.satellite;

import com.blazecake.greg_test.Config;
import com.blazecake.greg_test.MyMod;
import com.blazecake.greg_test.SatelliteDishStructure;
import com.blazecake.greg_test.gui.SatelliteReconContainer;
import com.blazecake.greg_test.launch.SatelliteOrbitData;
import com.blazecake.greg_test.network.SatelliteNetwork;
import com.blazecake.greg_test.network.SatelliteScanDataMessage;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentText;
import net.minecraft.world.World;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

public class SatelliteMissionManager {

    public static final SatelliteMissionManager INSTANCE = new SatelliteMissionManager();

    private final List<SatelliteScanTask> activeScans = new ArrayList<SatelliteScanTask>();

    private final Map<SatelliteScanTask, EntityPlayerMP> scanOwners = new HashMap<SatelliteScanTask, EntityPlayerMP>();

    private final List<SatelliteScanData> completedScans = new ArrayList<SatelliteScanData>();

    private final Queue<ScanRequest> pendingScanRequests = new ConcurrentLinkedQueue<ScanRequest>();

    private final Map<SatelliteScanTask, SatellitePower> scanPower = new HashMap<SatelliteScanTask, SatellitePower>();

    // Dish -> tick when it can scan again. Not saved across game restarts.
    private final Map<String, Long> cooldowns = new HashMap<String, Long>();

    private long tickCounter;

    private SatelliteMissionManager() {}

    public SatelliteScanTask startScan(World world, int targetX, int targetZ) {

        if (isScanning(world, targetX, targetZ)) {
            throw new IllegalStateException("A scan is already running at these coordinates");
        }

        SatelliteScanTask task = SatelliteScanner.startScan(world, targetX, targetZ);

        activeScans.add(task);

        return task;
    }

    public boolean isScanning(World world, int targetX, int targetZ) {

        for (SatelliteScanTask task : activeScans) {

            if (task.getTargetX() == targetX && task.getTargetZ() == targetZ
                && task.getDimensionId() == world.provider.dimensionId) {

                return true;
            }
        }

        return false;
    }

    public void queueScanRequest(

        EntityPlayerMP player, int controllerX, int controllerY, int controllerZ, int targetX, int targetZ) {
        pendingScanRequests.add(new ScanRequest(player, controllerX, controllerY, controllerZ, targetX, targetZ));
    }

    private void processPendingScanRequests() {

        ScanRequest request;

        while ((request = pendingScanRequests.poll()) != null) {

            EntityPlayerMP player = request.player;

            if (player == null || !player.isEntityAlive()) {
                continue;
            }

            if (!(player.openContainer instanceof SatelliteReconContainer)) {
                continue;
            }

            SatelliteReconContainer container = (SatelliteReconContainer) player.openContainer;

            if (container.getControllerX() != request.controllerX || container.getControllerY() != request.controllerY
                || container.getControllerZ() != request.controllerZ) {
                continue;
            }

            World world = player.getEntityWorld();

            if (world.getBlock(request.controllerX, request.controllerY, request.controllerZ) != MyMod.gregTestBlock) {

                player.addChatMessage(new ChatComponentText("Satellite controller no longer exists!"));
                continue;
            }

            boolean foundationValid = SatelliteDishStructure
                .checkFoundation(world, request.controllerX, request.controllerY, request.controllerZ);

            boolean supportsValid = SatelliteDishStructure
                .checkSupports(world, request.controllerX, request.controllerY, request.controllerZ);

            boolean reflectorValid = SatelliteDishStructure
                .checkReflector(world, request.controllerX, request.controllerY + 10, request.controllerZ);

            if (!foundationValid || !supportsValid || !reflectorValid) {
                player.addChatMessage(new ChatComponentText("Satellite dish structure is no longer valid!"));
                continue;
            }

            SatelliteOrbitData orbitData = SatelliteOrbitData.get(world);
            String satelliteId = orbitData.getLink(world.provider.dimensionId,
                request.controllerX, request.controllerY, request.controllerZ);

            if (satelliteId == null) {
                player.addChatMessage(new ChatComponentText("This dish isn't connected to a satellite."));
                continue;
            }
            String dish = System.identityHashCode(world) + ":"
                + request.controllerX
                + ":"
                + request.controllerY
                + ":"
                + request.controllerZ;

            Long readyAt = cooldowns.get(dish);

            if (readyAt != null && readyAt > tickCounter) {
                player.addChatMessage(
                    new ChatComponentText("Dish recharging: " + ((readyAt - tickCounter + 19) / 20) + "s left."));
                continue;
            }

            double distance = Math
                .hypot((double) request.targetX - request.controllerX, (double) request.targetZ - request.controllerZ);

            long euPerTick = Config.scanEuPerTick + (long) (distance / 1000.0 * Config.scanExtraEuPerKilometre);

            SatellitePower power = new SatellitePower(
                world,
                request.controllerX,
                request.controllerY,
                request.controllerZ,
                euPerTick);

            if (!power.hasPower()) {
                player.addChatMessage(
                    new ChatComponentText(
                        "Need an energy hatch in the foundation able to supply " + euPerTick + " EU/t."));
                continue;
            }

            try {
                SatelliteScanTask task = startScan(world, request.targetX, request.targetZ);

                scanOwners.put(task, player);
                scanPower.put(task, power);
                cooldowns.put(dish, tickCounter + Config.scanCooldownSeconds * 20L);
                orbitData.setLocation(satelliteId, request.targetX, request.targetZ);
                player.addChatMessage(new ChatComponentText("Drawing " + euPerTick + " EU/t."));

                player.addChatMessage(
                    new ChatComponentText(
                        "Reconnaissance scan started at X=" + request.targetX + ", Z=" + request.targetZ));
            } catch (IllegalStateException exception) {
                player.addChatMessage(new ChatComponentText(exception.getMessage()));
            }
        }
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {

        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        tickCounter++;
        SatelliteLinkManager.INSTANCE.process();

        processPendingScanRequests();

        Iterator<SatelliteScanTask> iterator = activeScans.iterator();

        while (iterator.hasNext()) {

            SatelliteScanTask task = iterator.next();

            SatellitePower power = scanPower.get(task);

            if (power != null && !power.drain()) {
                EntityPlayerMP owner = scanOwners.remove(task);

                if (owner != null && owner.isEntityAlive()) {
                    owner.addChatMessage(new ChatComponentText("Scan failed: power lost."));
                }

                scanPower.remove(task);
                iterator.remove();
                continue;
            }

            task.processTick();

            if (task.isComplete() || task.isCancelled()) {
                scanPower.remove(task);
            }

            if (task.isComplete()) {

                SatelliteScanData result = task.getResult();

                File scanFile = new File(
                    getScanDirectory(),
                    "scan_" + result.getTargetX() + "_" + result.getTargetZ() + "_" + result.getDimensionId() + ".dat");

                try {
                    SatelliteScanStorage.save(result, scanFile);
                    completedScans.add(result);

                } catch (IOException exception) {
                    exception.printStackTrace();

                    MinecraftServer.getServer()
                        .getConfigurationManager()
                        .sendChatMsg(new ChatComponentText("Satellite scan completed, but saving failed!"));
                }
                EntityPlayerMP owner = scanOwners.remove(task);

                if (owner != null && owner.isEntityAlive()) {

                    SatelliteNetwork.CHANNEL.sendTo(new SatelliteScanDataMessage(result), owner);

                    owner.addChatMessage(new ChatComponentText("Reconnaissance data transmitted to viewer!"));
                }

                World world = MinecraftServer.getServer()
                    .worldServerForDimension(result.getDimensionId());

                if (world != null) {
                    MinecraftServer.getServer()
                        .getConfigurationManager()
                        .sendChatMsg(
                            new ChatComponentText(
                                "Satellite scan complete! Detected " + result.getBlockCount() + " unusual blocks."));
                }

                iterator.remove();

            } else if (task.isCancelled()) {
                EntityPlayerMP owner = scanOwners.remove(task);

                if (owner != null && owner.isEntityAlive()) {
                    owner.addChatMessage(new ChatComponentText("Scan lost: target chunks unloaded."));
                }
                iterator.remove();
            }
        }
    }

    public SatelliteScanData getNextCompletedScan() {

        if (completedScans.isEmpty()) {
            return null;
        }

        return completedScans.remove(0);
    }

    public int getActiveScanCount() {
        return activeScans.size();
    }

    public int getCompletedScanCount() {
        return completedScans.size();
    }

    private File getScanDirectory() {

        File worldDirectory = MinecraftServer.getServer()
            .getEntityWorld()
            .getSaveHandler()
            .getWorldDirectory();

        return new File(worldDirectory, "data/greg_test");
    }

    private static class ScanRequest {

        private final EntityPlayerMP player;
        private final int controllerX;
        private final int controllerY;
        private final int controllerZ;
        private final int targetX;
        private final int targetZ;

        private ScanRequest(EntityPlayerMP player, int controllerX, int controllerY, int controllerZ, int targetX,
            int targetZ) {
            this.player = player;
            this.controllerX = controllerX;
            this.controllerY = controllerY;
            this.controllerZ = controllerZ;
            this.targetX = targetX;
            this.targetZ = targetZ;
        }
    }
}
