package com.blazecake.greg_test;

import net.minecraft.item.Item;
import net.minecraftforge.client.MinecraftForgeClient;

import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

public class ClientProxy extends CommonProxy {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
    }

    @Override
    public void init(FMLInitializationEvent event) {
        super.init(event);

        // Register the renderer for the placed block
        ClientRegistry
            .bindTileEntitySpecialRenderer(TileEntitySatelliteComponent.class, new RenderSatelliteComponent());

        // Register the renderer for the inventory item
        MinecraftForgeClient
            .registerItemRenderer(Item.getItemFromBlock(MyMod.satelliteBlock), new ItemRenderSatellite());
    }
}
