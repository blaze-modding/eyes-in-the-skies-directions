
package com.blazecake.greg_test.satellite;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

public class SatelliteScanTask {

    private static final int BLOCKS_PER_TICK = 1024;
    private static final int TOTAL_BLOCKS = SatelliteScanData.SCAN_SIZE * SatelliteScanData.SCAN_SIZE
        * SatelliteScanData.WORLD_HEIGHT;

    private final World world;
    private final SatelliteScanData scanData;

    private int currentIndex;
    private boolean complete;
    private boolean cancelled;

    public SatelliteScanTask(World world, int targetX, int targetZ) {

        if (world == null) {
            throw new IllegalArgumentException("World cannot be null");
        }

        if (world.isRemote) {
            throw new IllegalArgumentException("Scans must run on the server");
        }

        if (!SatelliteScanner.isAreaLoaded(world, targetX, targetZ)) {
            throw new IllegalStateException("Not enough data to make terrain map");
        }

        this.world = world;

        this.scanData = new SatelliteScanData(targetX, targetZ, world.provider.dimensionId);
    }

    public void processTick() {

        if (complete || cancelled) {
            return;
        }

        int processedThisTick = 0;

        while (processedThisTick < BLOCKS_PER_TICK && currentIndex < TOTAL_BLOCKS) {

            scanNextBlock();

            currentIndex++;
            processedThisTick++;
        }

        if (currentIndex >= TOTAL_BLOCKS) {
            complete = true;
        }
    }

    private void scanNextBlock() {

        int y = currentIndex % SatelliteScanData.WORLD_HEIGHT;

        int columnIndex = currentIndex / SatelliteScanData.WORLD_HEIGHT;

        int offsetZ = (columnIndex % SatelliteScanData.SCAN_SIZE) - SatelliteScanData.SCAN_RADIUS;

        int offsetX = (columnIndex / SatelliteScanData.SCAN_SIZE) - SatelliteScanData.SCAN_RADIUS;

        int worldX = scanData.getTargetX() + offsetX;
        int worldZ = scanData.getTargetZ() + offsetZ;

        Block block = world.getBlock(worldX, y, worldZ);

        if (block == Blocks.air) {
            return;
        }

        String registryName = SatelliteScanner.getRegistryName(block);

        if (registryName == null || SatelliteScanner.isHiddenBlock(registryName)) {
            return;
        }

        int metadata = world.getBlockMetadata(worldX, y, worldZ);

        scanData.addBlock(offsetX, y, offsetZ, registryName, metadata);
    }

    public void cancel() {
        cancelled = true;
    }

    public boolean isComplete() {
        return complete;
    }

    public boolean isCancelled() {
        return cancelled;
    }

    public int getProcessedBlockCount() {
        return currentIndex;
    }

    public int getTotalBlockCount() {
        return TOTAL_BLOCKS;
    }

    public float getProgress() {
        return (float) currentIndex / TOTAL_BLOCKS;
    }

    public int getTargetX() {
        return scanData.getTargetX();
    }

    public int getTargetZ() {
        return scanData.getTargetZ();
    }

    public int getDimensionId() {
        return scanData.getDimensionId();
    }

    public SatelliteScanData getResult() {

        if (!complete) {
            throw new IllegalStateException("Satellite scan is not complete");
        }

        return scanData;
    }
}
