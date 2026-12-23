package com.blazecake.greg_test.launch;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

@SideOnly(Side.CLIENT)
public class RenderRocket extends Render {

    private static final ResourceLocation TEXTURE = new ResourceLocation("greg_test", "textures/entity/rocket.png");
    private static final ResourceLocation MODEL = new ResourceLocation("greg_test", "models/rocket.quads");    private boolean logged;

    // The model is ~15.7 blocks tall; this scales it to ~30 blocks to match the structure.
    private static final float SCALE = 1.91F;

    private int displayList = -1;
    private boolean loadFailed;

    private void buildDisplayList() {
        List<float[]> verts = new ArrayList<float[]>();

        try {
            InputStream stream = Minecraft.getMinecraft()
                .getResourceManager()
                .getResource(MODEL)
                .getInputStream();
            BufferedReader reader = new BufferedReader(new InputStreamReader(stream, "UTF-8"));
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isEmpty() || line.charAt(0) == '#') continue;
                String[] p = line.trim()
                    .split(" ");
                float[] v = new float[8];
                for (int i = 0; i < 8; i++) v[i] = Float.parseFloat(p[i]);
                verts.add(v);
            }
            reader.close();
        } catch (Exception exception) {
            System.out.println("[greg_test] rocket model load failed: " + exception);
            loadFailed = true;
            return;
        }

        displayList = GL11.glGenLists(1);
        GL11.glNewList(displayList, GL11.GL_COMPILE);
        GL11.glBegin(GL11.GL_QUADS);
        for (float[] v : verts) {
            GL11.glTexCoord2f(v[3], v[4]);
            GL11.glNormal3f(v[5], v[6], v[7]);
            GL11.glVertex3f(v[0], v[1], v[2]);
        }
        GL11.glEnd();
        GL11.glEndList();
    }

    @Override
    public void doRender(Entity entity, double x, double y, double z, float yaw, float partialTicks) {
        System.out.println("[greg_test] rocket doRender called, list=" + displayList + " failed=" + loadFailed);

        if (displayList < 0 && !loadFailed) {
            buildDisplayList();
        }
        if (displayList < 0) return;

        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glPushMatrix();
        GL11.glTranslated(x, y, z);
        GL11.glScalef(SCALE, SCALE, SCALE);
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glAlphaFunc(GL11.GL_GREATER, 0.1F);

        int light = entity.getBrightnessForRender(partialTicks);
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, (light % 65536) / 1.0F, (light / 65536) / 1.0F);

        bindTexture(TEXTURE);
        GL11.glCallList(displayList);

        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
        GL11.glPopMatrix();
        if (!logged) { logged = true; System.out.println("[greg_test] rocket render: list=" + displayList + " failed=" + loadFailed); }
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return TEXTURE;
    }
}
