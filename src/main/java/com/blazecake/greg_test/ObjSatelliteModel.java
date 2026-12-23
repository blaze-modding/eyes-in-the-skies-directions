
package com.blazecake.greg_test;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

public class ObjSatelliteModel {

    private static final String MODID = "greg_test";

    private final Map<String, List<float[]>> materials = new HashMap<String, List<float[]>>();

    private final Map<String, ResourceLocation> textures = new HashMap<String, ResourceLocation>();

    public ObjSatelliteModel() {
        loadModel();
    }

    private void loadModel() {
        List<float[]> vertices = new ArrayList<float[]>();
        List<float[]> uvs = new ArrayList<float[]>();

        String currentMaterial = null;

        try {
            ResourceLocation modelLocation = new ResourceLocation(MODID, "models/reciever_model.obj");

            InputStream stream = ObjSatelliteModel.class.getResourceAsStream("/models/reciever_model.obj");

            if (stream == null) {
                throw new RuntimeException("Could not find reciever_model.obj!");
            }

            BufferedReader reader = new BufferedReader(new InputStreamReader(stream, "UTF-8"));

            String line;

            while ((line = reader.readLine()) != null) {
                line = line.trim();

                if (line.startsWith("v ")) {
                    String[] p = line.split("\\s+");
                    vertices
                        .add(new float[] { Float.parseFloat(p[1]), Float.parseFloat(p[2]), Float.parseFloat(p[3]) });
                }

                else if (line.startsWith("vt ")) {
                    String[] p = line.split("\\s+");
                    uvs.add(new float[] { Float.parseFloat(p[1]), Float.parseFloat(p[2]) });
                }

                else if (line.startsWith("usemtl ")) {
                    currentMaterial = line.substring(7)
                        .trim();

                    if (!materials.containsKey(currentMaterial)) {
                        materials.put(currentMaterial, new ArrayList<float[]>());
                    }
                }

                else if (line.startsWith("f ")) {
                    if (currentMaterial == null) {
                        continue;
                    }

                    String[] points = line.substring(2)
                        .trim()
                        .split("\\s+");

                    // Triangulate polygon faces.
                    for (int i = 1; i < points.length - 1; i++) {
                        String[] triangle = { points[0], points[i], points[i + 1] };

                        float[][] triangleVertices = new float[3][3];
                        float[][] triangleUVs = new float[3][2];

                        for (int j = 0; j < 3; j++) {
                            String[] indices = triangle[j].split("/");

                            int vertexIndex = Integer.parseInt(indices[0]);
                            int uvIndex = Integer.parseInt(indices[1]);

                            if (vertexIndex < 0) {
                                vertexIndex = vertices.size() + vertexIndex + 1;
                            }

                            if (uvIndex < 0) {
                                uvIndex = uvs.size() + uvIndex + 1;
                            }

                            triangleVertices[j] = vertices.get(vertexIndex - 1);

                            float[] uv = uvs.get(uvIndex - 1);
                            triangleUVs[j] = new float[] { uv[0], 1.0F - uv[1] };
                        }

                        float[] a = triangleVertices[0];
                        float[] b = triangleVertices[1];
                        float[] c = triangleVertices[2];

                        float ux = b[0] - a[0];
                        float uy = b[1] - a[1];
                        float uz = b[2] - a[2];

                        float vx = c[0] - a[0];
                        float vy = c[1] - a[1];
                        float vz = c[2] - a[2];

                        float nx = uy * vz - uz * vy;
                        float ny = uz * vx - ux * vz;
                        float nz = ux * vy - uy * vx;

                        float length = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);

                        if (length != 0) {
                            nx /= length;
                            ny /= length;
                            nz /= length;
                        }

                        List<float[]> output = materials.get(currentMaterial);

                        for (int j = 0; j < 3; j++) {
                            float[] v = triangleVertices[j];
                            float[] uv = triangleUVs[j];

                            output.add(new float[] { v[0], v[1], v[2], uv[0], uv[1], nx, ny, nz });
                        }
                    }
                }
            }

            reader.close();

            loadMaterials();

        } catch (Exception e) {
            throw new RuntimeException("Could not load satellite OBJ model!", e);
        }
    }

    private void loadMaterials() {
        try {
            ResourceLocation mtlLocation = new ResourceLocation(MODID, "models/reciever_model.mtl");

            InputStream stream = ObjSatelliteModel.class.getResourceAsStream("/models/reciever_model.mtl");

            if (stream == null) {
                throw new RuntimeException("Could not find reciever_model.mtl!");
            }

            BufferedReader reader = new BufferedReader(new InputStreamReader(stream, "UTF-8"));

            String currentMaterial = null;
            String line;

            while ((line = reader.readLine()) != null) {
                line = line.trim();

                if (line.startsWith("newmtl ")) {
                    currentMaterial = line.substring(7)
                        .trim();
                }

                else if (line.startsWith("map_Kd ") && currentMaterial != null) {

                    String filename = line.substring(7)
                        .trim();

                    textures.put(currentMaterial, new ResourceLocation(MODID, "textures/models/" + filename));
                }
            }

            reader.close();

        } catch (Exception e) {
            throw new RuntimeException("Could not load satellite MTL materials!", e);
        }
    }

    public void render() {
        for (String material : materials.keySet()) {
            ResourceLocation texture = textures.get(material);

            if (texture == null) {
                throw new RuntimeException("Missing texture assignment for material: " + material);
            }

            Minecraft.getMinecraft().renderEngine.bindTexture(texture);

            List<float[]> faces = materials.get(material);

            Tessellator tessellator = Tessellator.instance;
            tessellator.startDrawing(GL11.GL_TRIANGLES);

            for (float[] vertex : faces) {
                tessellator.setNormal(vertex[5], vertex[6], vertex[7]);

                tessellator.addVertexWithUV(vertex[0], vertex[1], vertex[2], vertex[3], vertex[4]);
            }

            tessellator.draw();
        }
    }
}
