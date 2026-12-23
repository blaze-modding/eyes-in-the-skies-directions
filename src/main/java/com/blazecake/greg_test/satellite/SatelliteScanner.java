
package com.blazecake.greg_test.satellite;

import net.minecraft.block.Block;
import net.minecraft.world.World;

import com.blazecake.greg_test.Config;

import cpw.mods.fml.common.registry.GameRegistry;

public class SatelliteScanner {

    public static SatelliteScanTask startScan(World world, int targetX, int targetZ) {
        return new SatelliteScanTask(world, targetX, targetZ);
    }

    static boolean isAreaLoaded(World world, int targetX, int targetZ) {

        int minX = targetX - SatelliteScanData.SCAN_RADIUS;
        int maxX = targetX + SatelliteScanData.SCAN_RADIUS;
        int minZ = targetZ - SatelliteScanData.SCAN_RADIUS;
        int maxZ = targetZ + SatelliteScanData.SCAN_RADIUS;

        int minChunkX = minX >> 4;
        int maxChunkX = maxX >> 4;
        int minChunkZ = minZ >> 4;
        int maxChunkZ = maxZ >> 4;

        for (int chunkX = minChunkX; chunkX <= maxChunkX; chunkX++) {
            for (int chunkZ = minChunkZ; chunkZ <= maxChunkZ; chunkZ++) {

                if (!world.getChunkProvider()
                    .chunkExists(chunkX, chunkZ)) {
                    return false;
                }
            }
        }

        return true;
    }

    static String getRegistryName(Block block) {

        GameRegistry.UniqueIdentifier identifier = GameRegistry.findUniqueIdentifierFor(block);

        if (identifier == null) {
            return null;
        }

        return identifier.toString();
    }

    static boolean isHiddenBlock(String registryName) {

        for (String hiddenBlock : Config.hiddenBlocks) {
            if (hiddenBlock.equals(registryName)) {
                return true;
            }
        }

        return false;
    }
}
