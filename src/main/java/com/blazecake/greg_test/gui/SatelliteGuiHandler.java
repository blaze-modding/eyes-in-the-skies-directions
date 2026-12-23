package com.blazecake.greg_test.gui;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import cpw.mods.fml.common.network.IGuiHandler;

public class SatelliteGuiHandler implements IGuiHandler {

    public static final int SATELLITE_RECON_GUI = 0;

    @Override
    public Object getServerGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        if (id == SATELLITE_RECON_GUI) {
            return new SatelliteReconContainer(world, x, y, z);
        }

        return null;
    }

    @Override
    public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        if (id == SATELLITE_RECON_GUI) {
            return new SatelliteReconGui(x, y, z);
        }

        return null;
    }
}
