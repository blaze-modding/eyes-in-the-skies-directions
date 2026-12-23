
package com.blazecake.greg_test.satellite;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SatelliteScanData {

    public static final int SCAN_SIZE = 33;
    public static final int SCAN_RADIUS = 16;
    public static final int WORLD_HEIGHT = 256;

    private final int targetX;
    private final int targetZ;
    private final int dimensionId;

    private final List<ScannedBlock> blocks = new ArrayList<ScannedBlock>();

    public SatelliteScanData(int targetX, int targetZ, int dimensionId) {
        this.targetX = targetX;
        this.targetZ = targetZ;
        this.dimensionId = dimensionId;
    }

    public void addBlock(int offsetX, int y, int offsetZ, String registryName, int metadata) {

        if (offsetX < -SCAN_RADIUS || offsetX > SCAN_RADIUS) {
            throw new IllegalArgumentException("X offset outside scan area");
        }

        if (offsetZ < -SCAN_RADIUS || offsetZ > SCAN_RADIUS) {
            throw new IllegalArgumentException("Z offset outside scan area");
        }

        if (y < 0 || y >= WORLD_HEIGHT) {
            throw new IllegalArgumentException("Y coordinate outside world height");
        }

        if (registryName == null || registryName.isEmpty()) {
            throw new IllegalArgumentException("Block registry name cannot be empty");
        }

        blocks.add(new ScannedBlock(offsetX, y, offsetZ, registryName, metadata));
    }

    public int getTargetX() {
        return targetX;
    }

    public int getTargetZ() {
        return targetZ;
    }

    public int getDimensionId() {
        return dimensionId;
    }

    public List<ScannedBlock> getBlocks() {
        return Collections.unmodifiableList(blocks);
    }

    public int getBlockCount() {
        return blocks.size();
    }

    public static class ScannedBlock {

        private final int offsetX;
        private final int y;
        private final int offsetZ;
        private final String registryName;
        private final int metadata;

        public ScannedBlock(int offsetX, int y, int offsetZ, String registryName, int metadata) {
            this.offsetX = offsetX;
            this.y = y;
            this.offsetZ = offsetZ;
            this.registryName = registryName;
            this.metadata = metadata;
        }

        public int getOffsetX() {
            return offsetX;
        }

        public int getY() {
            return y;
        }

        public int getOffsetZ() {
            return offsetZ;
        }

        public String getRegistryName() {
            return registryName;
        }

        public int getMetadata() {
            return metadata;
        }
    }
}
