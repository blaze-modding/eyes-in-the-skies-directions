package com.blazecake.greg_test.gui;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.world.World;

import com.blazecake.greg_test.MyMod;

public class SatelliteReconContainer extends Container {

    private final World world;
    private final int x;
    private final int y;
    private final int z;

    public SatelliteReconContainer(World world, int x, int y, int z) {
        this.world = world;
        this.x = x;
        this.y = y;
        this.z = z;
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {

        if (world.getBlock(x, y, z) != MyMod.gregTestBlock) {
            return false;
        }

        double dx = player.posX - (x + 0.5);
        double dy = player.posY - (y + 0.5);
        double dz = player.posZ - (z + 0.5);

        return dx * dx + dy * dy + dz * dz <= 64.0;
    }

    public int getControllerX() {
        return x;
    }

    public int getControllerY() {
        return y;
    }

    public int getControllerZ() {
        return z;
    }
}
