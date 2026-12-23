package com.blazecake.greg_test;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;

public class SatelliteDishPanel extends Block {

    public SatelliteDishPanel() {
        super(Material.iron);

        setBlockName("satelliteDishPanel");
        setBlockTextureName(MyMod.MODID + ":satelliteDishPanel");
        setHardness(3.0F);
        setResistance(5.0F);

        setCreativeTab(net.minecraft.creativetab.CreativeTabs.tabBlock);
    }
}
