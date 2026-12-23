package com.blazecake.greg_test.gui;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;

import org.joml.Vector3f;

import com.blazecake.greg_test.satellite.SatelliteScanData;

import blockrenderer6343.client.renderer.ImmediateWorldSceneRenderer;
import blockrenderer6343.client.world.TrackedDummyWorld;

public class SatelliteScenePreview {

    private TrackedDummyWorld previewWorld;
    private ImmediateWorldSceneRenderer renderer;

    private Vector3f cameraCenter;

    private int loadedBlockCount;
    private int maxLayer;
    private int currentLayer = -1;

    private float initialDistance;
    private float cameraDistance;

    private double cameraYaw;
    private double cameraPitch;

    private static final float MIN_ZOOM = 8.0F;
    private static final float MAX_ZOOM = 500.0F;

    public void loadScan(SatelliteScanData scanData) {

        previewWorld = new TrackedDummyWorld();
        renderer = null;
        cameraCenter = null;

        loadedBlockCount = 0;
        currentLayer = -1;
        maxLayer = 0;

        if (scanData == null) {
            return;
        }

        for (SatelliteScanData.ScannedBlock scannedBlock : scanData.getBlocks()) {

            Object object = Block.blockRegistry.getObject(scannedBlock.getRegistryName());

            if (!(object instanceof Block)) {
                continue;
            }

            Block block = (Block) object;

            if (block == Blocks.air) {
                continue;
            }

            int x = scannedBlock.getOffsetX() + SatelliteScanData.SCAN_RADIUS;
            int y = scannedBlock.getY();
            int z = scannedBlock.getOffsetZ() + SatelliteScanData.SCAN_RADIUS;

            boolean placed = previewWorld.setBlock(x, y, z, block, scannedBlock.getMetadata(), 2);

            if (placed) {
                loadedBlockCount++;
            }
        }

        if (loadedBlockCount == 0) {
            return;
        }

        renderer = new ImmediateWorldSceneRenderer(previewWorld);

        Vector3f minimum = previewWorld.getMinPos();
        Vector3f size = previewWorld.getSize();

        cameraCenter = new Vector3f(minimum.x + size.x / 2.0F, minimum.y + size.y / 2.0F, minimum.z + size.z / 2.0F);

        maxLayer = Math.max(0, (int) Math.ceil(size.y) - 1);

        // Frame the horizontal scan area instead of the entire world height.
        float horizontalSize = Math.max(size.x, size.z);

        initialDistance = Math.max(18.0F, horizontalSize * 1.15F);
        cameraDistance = initialDistance;

        cameraYaw = Math.toRadians(45.0);
        cameraPitch = Math.toRadians(30.0);

        renderer.setRenderAllBlocks();

        updateCamera();
    }

    private void updateCamera() {

        if (renderer == null || cameraCenter == null) {
            return;
        }

        renderer.setCameraLookAt(cameraCenter, cameraDistance, cameraYaw, cameraPitch);
    }

    // Rotation controls
    public void dragCamera(int deltaX, int deltaY) {

        // Horizontal mouse movement rotates the camera.
        cameraYaw += deltaX * 0.012F;

        // Vertical mouse movement adjusts camera elevation.
        cameraPitch -= deltaY * 0.012F;

        // Prevent the camera from flipping upside down.
        cameraPitch = Math.max(Math.toRadians(10.0), Math.min(Math.toRadians(80.0), cameraPitch));

        updateCamera();
    }

    public void rotateLeft() {
        cameraYaw -= Math.toRadians(15.0);
        updateCamera();
    }

    public void rotateRight() {
        cameraYaw += Math.toRadians(15.0);
        updateCamera();
    }

    public void tiltUp() {
        cameraPitch = Math.min(Math.toRadians(80.0), cameraPitch + Math.toRadians(10.0));

        updateCamera();
    }

    public void tiltDown() {
        cameraPitch = Math.max(Math.toRadians(10.0), cameraPitch - Math.toRadians(10.0));

        updateCamera();
    }

    // Zoom controls

    public void zoomIn() {
        cameraDistance = Math.max(MIN_ZOOM, cameraDistance * 0.8F);

        updateCamera();
    }

    public void zoomOut() {
        cameraDistance = Math.min(MAX_ZOOM, cameraDistance * 1.25F);

        updateCamera();
    }

    // Vertical layer controls

    public void changeLayer(int direction) {

        if (renderer == null) {
            return;
        }

        if (currentLayer == -1) {
            currentLayer = direction < 0 ? maxLayer : 0;
        } else {
            currentLayer += direction;
        }

        currentLayer = Math.max(0, Math.min(maxLayer, currentLayer));

        renderer.setRenderYLayer(currentLayer);

        Vector3f minimum = previewWorld.getMinPos();

        cameraCenter.y = minimum.y + currentLayer + 0.5F;

        updateCamera();
    }

    public void showAllLayers() {

        if (renderer == null) {
            return;
        }

        currentLayer = -1;

        renderer.setRenderAllBlocks();

        Vector3f minimum = previewWorld.getMinPos();
        Vector3f size = previewWorld.getSize();

        cameraCenter.y = minimum.y + size.y / 2.0F;

        updateCamera();
    }

    public void resetView() {

        if (renderer == null) {
            return;
        }

        cameraYaw = Math.toRadians(45.0);
        cameraPitch = Math.toRadians(30.0);
        cameraDistance = initialDistance;

        showAllLayers();
    }

    public String getLayerLabel() {

        if (currentLayer == -1) {
            return "Layer: ALL";
        }

        return "Layer: " + ((int) previewWorld.getMinPos().y + currentLayer);
    }

    // Rendering

    public void render(int left, int top, int width, int height, int mouseX, int mouseY) {
        if (renderer != null) {
            renderer.render(left, top, width, height, mouseX, mouseY);
        }
    }

    public int getLoadedBlockCount() {
        return loadedBlockCount;
    }

    public boolean hasRenderer() {
        return renderer != null;
    }
}
