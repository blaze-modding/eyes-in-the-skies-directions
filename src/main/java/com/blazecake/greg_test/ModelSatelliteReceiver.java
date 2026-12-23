package com.blazecake.greg_test;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;

public class ModelSatelliteReceiver extends ModelBase {

    // Declares the 3D model box pieces using 1.7.10 standard ModelRenderer
    public ModelRenderer supportPole;
    public ModelRenderer receiverHead;

    public ModelSatelliteReceiver() {
        // Defines the texture canvas map size sheet (standard 64x32 pixels)
        this.textureWidth = 64;
        this.textureHeight = 32;

        // 1. Create the vertical support pole part
        this.supportPole = new ModelRenderer(this, 0, 0);
        this.supportPole.addBox(-2.0F, 0.0F, -2.0F, 4, 12, 4); // dimensions: width, height, depth
        this.supportPole.setRotationPoint(0.0F, 12.0F, 0.0F); // placement coordinates

        // 2. Create the rectangular satellite feed horn head box on top
        this.receiverHead = new ModelRenderer(this, 16, 0);
        this.receiverHead.addBox(-4.0F, -4.0F, -6.0F, 8, 5, 12);
        this.receiverHead.setRotationPoint(0.0F, 12.0F, 0.0F);
    }

    @Override
    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
        // Draws each 3D box segment onto the screen
        this.supportPole.render(f5);
        this.receiverHead.render(f5);
    }
}
