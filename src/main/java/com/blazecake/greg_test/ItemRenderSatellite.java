package com.blazecake.greg_test;

import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer;

import org.lwjgl.opengl.GL11;

public class ItemRenderSatellite implements IItemRenderer {

    private final ObjSatelliteModel model = new ObjSatelliteModel();

    @Override
    public boolean handleRenderType(ItemStack item, ItemRenderType type) {
        return true;
    }

    @Override
    public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
        return false;
    }

    @Override
    public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
        GL11.glPushMatrix();

        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_LIGHTING);

        switch (type) {
            case INVENTORY:
                GL11.glTranslatef(0.0F, -0.5F, 0.4F);
                GL11.glRotatef(25.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
                break;

            case EQUIPPED:
            case EQUIPPED_FIRST_PERSON, ENTITY:
                GL11.glTranslatef(0.0F, -0.5F, 0.0F);
                break;

            default:
                break;
        }

        model.render();

        GL11.glPopMatrix();
    }
}
