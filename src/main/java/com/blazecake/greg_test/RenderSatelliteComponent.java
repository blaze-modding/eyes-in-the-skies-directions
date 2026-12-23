
package com.blazecake.greg_test;

import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;

import org.lwjgl.opengl.GL11;

public class RenderSatelliteComponent extends TileEntitySpecialRenderer {

    private final ObjSatelliteModel model = new ObjSatelliteModel();

    @Override
    public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks) {

        GL11.glPushMatrix();

        // Move the model into the block's world position.
        GL11.glTranslated(x + 0.5, y, z + 0.5);

        // Enable normal lighting and texture rendering.
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_LIGHTING);

        // Render the actual Blockbench OBJ model.
        model.render();

        GL11.glPopMatrix();
    }
}
