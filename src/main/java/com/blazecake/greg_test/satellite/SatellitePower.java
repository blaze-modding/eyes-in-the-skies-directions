package com.blazecake.greg_test.satellite;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.metatileentity.implementations.MTEHatchEnergy;

/** Draws scan power from a GT energy hatch in the 3x3 dish foundation. */
public class SatellitePower {

    private final World world;
    private final int x, y, z;
    private final int radius;
    public final long euPerTick;

    public SatellitePower(World world, int x, int y, int z, long euPerTick) {
        this(world, x, y, z, euPerTick, 1); // dish keeps its 3x3 foundation
    }

    public SatellitePower(World world, int x, int y, int z, long euPerTick, int radius) {
        this.world = world;
        this.x = x;
        this.y = y;
        this.z = z;
        this.euPerTick = euPerTick;
        this.radius = radius;
    }

    public static IGregTechTileEntity getHatch(World world, int x, int y, int z) {
        // Don't load chunks just to look for a hatch.
        if (!world.getChunkProvider()
            .chunkExists(x >> 4, z >> 4)) {
            return null;
        }
        TileEntity tile = world.getTileEntity(x, y, z);
        if (tile instanceof IGregTechTileEntity
            && ((IGregTechTileEntity) tile).getMetaTileEntity() instanceof MTEHatchEnergy) {
            return (IGregTechTileEntity) tile;
        }
        return null;
    }

    private IGregTechTileEntity findPoweredHatch() {
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                IGregTechTileEntity hatch = getHatch(world, x + dx, y, z + dz);
                if (hatch != null && hatch.getStoredEU() >= euPerTick) {
                    return hatch;
                }
            }
        }
        return null;
    }

    public boolean hasPower() {
        return findPoweredHatch() != null;
    }

    public boolean drain() {
        IGregTechTileEntity hatch = findPoweredHatch();
        return hatch != null && hatch.decreaseStoredEnergyUnits(euPerTick, false);
    }
}
