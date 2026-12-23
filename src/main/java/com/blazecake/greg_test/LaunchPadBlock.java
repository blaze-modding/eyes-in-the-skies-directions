package com.blazecake.greg_test;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;

public class LaunchPadBlock extends Block {

    public LaunchPadBlock() {
        super(Material.iron);

        setBlockName("LaunchPadBlock");
        setBlockTextureName(MyMod.MODID + ":Launchpad_Base");
        setHardness(3.0F);
        setResistance(5.0F);

        setCreativeTab(net.minecraft.creativetab.CreativeTabs.tabBlock);
    }
}
