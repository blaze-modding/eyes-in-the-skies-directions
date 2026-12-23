package com.blazecake.greg_test;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.IBlockAccess;

import org.lwjgl.opengl.GL11;

import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import cpw.mods.fml.client.registry.RenderingRegistry;

public class SatteliteBlockRenderer implements ISimpleBlockRenderingHandler {

    // Automatically assigns a unique render ID layout for your block
    public static final int RENDER_ID = RenderingRegistry.getNextAvailableRenderId();

    private final ModelSatellite model = new ModelSatellite();
    private static final ResourceLocation TEXTURE = new ResourceLocation("minecraft", "textures/blocks/iron_block.png");

    // 1. Draws your 3D model inside your hand, item slots, and creative tabs!
    @Override
    public void renderInventoryBlock(Block block, int metadata, int modelId, RenderBlocks renderer) {
        GL11.glPushMatrix();

        // Adjust these numbers to center and scale your model inside the 16x16 slot square
        GL11.glTranslatef(0.0F, -0.4F, 0.0F);
        GL11.glScalef(12.0F, 12.0F, 12.0F);

        // Blockbench models are usually inverted, so we flip it upright
        GL11.glRotatef(180F, 0.0F, 0.0F, 1.0F);
        GL11.glRotatef(180F, 1.0F, 0.0F, 0.0F);

        Minecraft.getMinecraft().renderEngine.bindTexture(TEXTURE);

        // Pass dummy variables to your ModelBase render system
        this.model.render(null, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0625F);

        GL11.glPopMatrix();
    }

    // 2. Draws your 3D model statically resting on the ground in the world
    @Override
    public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId,
        RenderBlocks renderer) {
        // Warning: Standard ModelBase classes do not natively support static chunk baking well
        // without an active GL matrix or advanced vertex arrays.
        // Because of this, it's safer to let your ClientProxy execute it.
        return false;
    }

    @Override
    public boolean shouldRender3DInInventory(int modelId) {
        return true; // Forces Minecraft to draw the 3D model in menus instead of a flat 2D icon
    }

    @Override
    public int getRenderId() {
        return RENDER_ID;
    }
}
