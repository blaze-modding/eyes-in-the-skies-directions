package com.blazecake.greg_test.launch;

import net.minecraft.world.World;

/**
 * A 3x3-based cylinder, 17 blocks tall, built from Heat Resistant Plating:
 * layer 1 is a solid 3x3 engine base, layers 2-12 are a hollow ring, layers 13-15
 * taper to a plus shape, and layers 16-17 are a single-block nose.
 */
public class RocketStructure {

    public static final int HEIGHT = 17;

    private static final int AREA = 2; // everything in the 5x5 around the rocket that isn't hull must be air

    /** layer is 1..HEIGHT above the pad, dx/dz are offsets from the pad's center. */
    public static boolean isHull(int layer, int dx, int dz) {
        int ring = Math.max(Math.abs(dx), Math.abs(dz));

        if (layer == 1) return ring <= 1; // engine base
        if (layer <= 12) return ring == 1; // hollow body
        if (layer <= 15) return Math.abs(dx) + Math.abs(dz) <= 1; // taper
        return ring == 0; // nose
    }

    public static boolean isFormed(World world, int x, int y, int z) {
        for (int layer = 1; layer <= HEIGHT; layer++) {
            for (int dx = -AREA; dx <= AREA; dx++) {
                for (int dz = -AREA; dz <= AREA; dz++) {
                    int bx = x + dx, by = y + layer, bz = z + dz;
                    if (isHull(layer, dx, dz)) {
                        if (world.getBlock(bx, by, bz) != LaunchContent.heatPlating) return false;
                    } else if (!world.isAirBlock(bx, by, bz)) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    public static void consume(World world, int x, int y, int z) {
        for (int layer = 1; layer <= HEIGHT; layer++) {
            for (int dx = -AREA; dx <= AREA; dx++) {
                for (int dz = -AREA; dz <= AREA; dz++) {
                    if (isHull(layer, dx, dz)) {
                        world.setBlockToAir(x + dx, y + layer, z + dz);
                    }
                }
            }
        }
    }
}
