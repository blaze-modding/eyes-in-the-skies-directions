package com.blazecake.greg_test.launch;

import net.minecraftforge.common.MinecraftForge;

import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class RocketClient {

    public static void register() {
        RenderingRegistry.registerEntityRenderingHandler(EntityRocket.class, new RenderRocket());

        RocketShake shake = new RocketShake();
        MinecraftForge.EVENT_BUS.register(shake); // camera setup event
        FMLCommonHandler.instance()
            .bus()
            .register(shake); // client tick event
    }
}
