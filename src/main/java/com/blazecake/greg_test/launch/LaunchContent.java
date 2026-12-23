package com.blazecake.greg_test.launch;

import net.minecraft.block.Block;
import net.minecraft.item.Item;

import com.blazecake.greg_test.MyMod;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.registry.EntityRegistry;
import cpw.mods.fml.common.registry.GameRegistry;

public class LaunchContent {

    public static Item satellite;
    public static Block launchPad;
    public static Block heatPlating;

    public static void register() {
        satellite = new ItemSatellite();
        GameRegistry.registerItem(satellite, "surveillanceSatellite");

        heatPlating = new Block(net.minecraft.block.material.Material.iron) {}
            .setBlockName("heatResistantPlating")
            .setBlockTextureName("greg_test:heat_resistant_plating")
            .setHardness(5.0F)
            .setResistance(30.0F)
            .setCreativeTab(MyMod.GREG_TEST_TAB);
        GameRegistry.registerBlock(heatPlating, "heatResistantPlating");

        launchPad = new BlockLaunchPad();
        GameRegistry.registerBlock(launchPad, "launchPad");
        GameRegistry.registerTileEntity(TileEntityLaunchPad.class, "greg_test_launchPad");

        EntityRegistry.registerModEntity(EntityRocket.class, "satelliteRocket", 0, MyMod.instance, 256, 1, true);

        if (FMLCommonHandler.instance()
            .getSide()
            .isClient()) {
            RocketClient.register();
        }
    }
}
