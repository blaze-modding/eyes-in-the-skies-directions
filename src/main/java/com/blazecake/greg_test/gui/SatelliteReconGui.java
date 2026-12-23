package com.blazecake.greg_test.gui;

import com.blazecake.greg_test.network.SatelliteLinkRequestMessage;
import com.blazecake.greg_test.network.SatelliteLinkStatusMessage;
import com.blazecake.greg_test.network.SatelliteNetwork;
import com.blazecake.greg_test.network.SatelliteScanDataMessage;
import com.blazecake.greg_test.network.SatelliteScanRequestMessage;
import com.blazecake.greg_test.satellite.SatelliteScanData;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import java.util.ArrayList;
import java.util.List;

public class SatelliteReconGui extends GuiScreen {

    private static final int VIEW_WIDTH = 300;
    private static final int MAX_VIEW_HEIGHT = 150;
    private static final int TITLE_HEIGHT = 16;
    private static final int CONTROLS_HEIGHT = 116;

    // Set in initGui() from the window size.
    private int viewTop;
    private int viewHeight;

    private final int controllerX;
    private final int controllerY;
    private final int controllerZ;

    private final SatelliteScenePreview scenePreview = new SatelliteScenePreview();

    private GuiTextField idField;
    private GuiTextField xField;
    private GuiTextField zField;

    private final List<GuiButton> mapButtons = new ArrayList<GuiButton>();
    private GuiButton reconButton;
    private GuiButton moveButton;
    private GuiButton connectButton;
    private GuiButton disconnectButton;

    private boolean draggingScene = false;

    private int lastDragX;
    private int lastDragY;

    private SatelliteScanData cachedScanData;

    private int lastStamp = -1;
    private boolean wasConnected;

    private String status = "";

    public SatelliteReconGui(int controllerX, int controllerY, int controllerZ) {
        this.controllerX = controllerX;
        this.controllerY = controllerY;
        this.controllerZ = controllerZ;

        // Forget any link state from a previous screen, then ask the server.
        SatelliteLinkStatusMessage.reset();
        sendLink(SatelliteLinkRequestMessage.QUERY, "", 0, 0);
    }

    private boolean isConnected() {
        return SatelliteLinkStatusMessage.connected;
    }

    private void sendLink(int action, String id, int x, int z) {
        SatelliteNetwork.CHANNEL
            .sendToServer(new SatelliteLinkRequestMessage(action, controllerX, controllerY, controllerZ, id, x, z));
    }

    private boolean isInsideScene(int mouseX, int mouseY) {

        int centerX = width / 2;

        int viewLeft = centerX - VIEW_WIDTH / 2;

        return mouseX >= viewLeft && mouseX <= viewLeft + VIEW_WIDTH
            && mouseY >= viewTop
            && mouseY <= viewTop + viewHeight;
    }

    @Override
    public void initGui() {

        int centerX = width / 2;
        int viewLeft = centerX - VIEW_WIDTH / 2;

        viewHeight = Math.max(40, Math.min(MAX_VIEW_HEIGHT, height - TITLE_HEIGHT - CONTROLS_HEIGHT));
        viewTop = Math.max(0, (height - TITLE_HEIGHT - viewHeight - CONTROLS_HEIGHT) / 2) + TITLE_HEIGHT;
        int controlsTop = viewTop + viewHeight + 6;

        String oldId = idField == null ? "" : idField.getText();
        String oldX = xField == null ? "" : xField.getText();
        String oldZ = zField == null ? "" : zField.getText();

        idField = new GuiTextField(fontRendererObj, centerX - 100, controlsTop + 53, 200, 20);
        idField.setMaxStringLength(20);
        idField.setText(oldId);

        xField = new GuiTextField(fontRendererObj, centerX - 100, controlsTop + 53, 95, 20);
        zField = new GuiTextField(fontRendererObj, centerX + 5, controlsTop + 53, 95, 20);
        xField.setMaxStringLength(11);
        zField.setMaxStringLength(11);
        xField.setText(oldX);
        zField.setText(oldZ);

        buttonList.clear();
        mapButtons.clear();

        int buttonWidth = 56;
        int startX = centerX - 148;

        // Rotation and zoom controls (only usable while connected)
        addControl(10, startX, controlsTop, buttonWidth, "Yaw -");
        addControl(11, startX + 60, controlsTop, buttonWidth, "Yaw +");
        addControl(12, startX + 120, controlsTop, buttonWidth, "Tilt -");
        addControl(13, startX + 180, controlsTop, buttonWidth, "Tilt +");
        addControl(14, startX + 240, controlsTop, buttonWidth, "Zoom -");

        addControl(15, startX, controlsTop + 20, buttonWidth, "Zoom +");
        addControl(16, startX + 60, controlsTop + 20, buttonWidth, "Layer -");
        addControl(17, startX + 120, controlsTop + 20, buttonWidth, "Layer +");
        addControl(18, startX + 180, controlsTop + 20, buttonWidth, "All");
        addControl(19, startX + 240, controlsTop + 20, buttonWidth, "Reset");

        reconButton = new GuiButton(0, centerX - 100, controlsTop + 78, 64, 20, "Begin Recon");
        moveButton = new GuiButton(2, centerX - 32, controlsTop + 78, 64, 20, "Move");
        connectButton = new GuiButton(3, centerX - 100, controlsTop + 78, 132, 20, "Connect");
        disconnectButton = new GuiButton(4, viewLeft + VIEW_WIDTH - 66, viewTop - 16, 66, 12, "Disconnect");

        buttonList.add(reconButton);
        buttonList.add(moveButton);
        buttonList.add(connectButton);
        buttonList.add(disconnectButton);
        buttonList.add(new GuiButton(1, centerX + 36, controlsTop + 78, 64, 20, "Close"));

        applyMode();
    }

    private void addControl(int id, int x, int y, int buttonWidth, String label) {
        GuiButton button = new GuiButton(id, x, y, buttonWidth, 18, label);
        mapButtons.add(button);
        buttonList.add(button);
    }

    /** Shows the controls that fit the current state: connect form, or map and satellite controls. */
    private void applyMode() {
        boolean connected = isConnected();

        for (GuiButton button : mapButtons) {
            button.visible = connected;
        }
        reconButton.visible = connected;
        moveButton.visible = connected;
        disconnectButton.visible = connected;
        connectButton.visible = !connected;

        idField.setFocused(!connected);
        if (connected) {
            xField.setFocused(false);
            zField.setFocused(false);
        }
    }

    private void refreshScanData() {

        SatelliteScanData current = SatelliteScanDataMessage.getLatestScanData();

        if (current == cachedScanData) {
            return;
        }

        cachedScanData = current;

        scenePreview.loadScan(current);

        if (current != null) {
            status = "Loaded " + scenePreview.getLoadedBlockCount() + " blocks.";
        }
    }

    private void refreshLinkStatus() {
        if (SatelliteLinkStatusMessage.stamp == lastStamp) {
            return;
        }
        lastStamp = SatelliteLinkStatusMessage.stamp;

        boolean connected = isConnected();

        if (!SatelliteLinkStatusMessage.note.isEmpty()) {
            status = SatelliteLinkStatusMessage.note;
        }

        // When a connection first appears, show where the satellite currently points.
        if (connected && !wasConnected) {
            xField.setText(Integer.toString(SatelliteLinkStatusMessage.locationX));
            zField.setText(Integer.toString(SatelliteLinkStatusMessage.locationZ));
            status = "Connected to " + SatelliteLinkStatusMessage.linkedId;
        }

        wasConnected = connected;
        applyMode();
    }

    @Override
    protected void actionPerformed(GuiButton button) {

        switch (button.id) {

            case 0:
                startReconnaissance();
                break;

            case 1:
                mc.thePlayer.closeScreen();
                break;

            case 2:
                moveSatellite();
                break;

            case 3:
                sendLink(SatelliteLinkRequestMessage.CONNECT, idField.getText(), 0, 0);
                status = "Connecting...";
                break;

            case 4:
                sendLink(SatelliteLinkRequestMessage.DISCONNECT, "", 0, 0);
                break;

            case 10:
                scenePreview.rotateLeft();
                break;

            case 11:
                scenePreview.rotateRight();
                break;

            case 12:
                scenePreview.tiltDown();
                break;

            case 13:
                scenePreview.tiltUp();
                break;

            case 14:
                scenePreview.zoomOut();
                break;

            case 15:
                scenePreview.zoomIn();
                break;

            case 16:
                scenePreview.changeLayer(-1);
                break;

            case 17:
                scenePreview.changeLayer(1);
                break;

            case 18:
                scenePreview.showAllLayers();
                break;

            case 19:
                scenePreview.resetView();
                break;

            default:
                break;
        }
    }

    private void moveSatellite() {
        try {
            int targetX = Integer.parseInt(xField.getText());
            int targetZ = Integer.parseInt(zField.getText());

            sendLink(SatelliteLinkRequestMessage.MOVE, "", targetX, targetZ);
            status = "Moving satellite...";
        } catch (NumberFormatException exception) {
            status = "Please enter valid X and Z coordinates.";
        }
    }

    private void startReconnaissance() {

        try {

            int targetX = Integer.parseInt(xField.getText());
            int targetZ = Integer.parseInt(zField.getText());

            SatelliteNetwork.CHANNEL
                .sendToServer(new SatelliteScanRequestMessage(controllerX, controllerY, controllerZ, targetX, targetZ));

            status = "Reconnaissance request sent!";

        } catch (NumberFormatException exception) {
            status = "Please enter valid X and Z coordinates.";
        }
    }

    @Override
    public void handleMouseInput() {

        super.handleMouseInput();

        int wheel = Mouse.getEventDWheel();

        if (wheel == 0 || !isConnected() || !scenePreview.hasRenderer()) {
            return;
        }

        // Convert physical mouse coordinates into GUI coordinates.
        int mouseX = Mouse.getEventX() * width / mc.displayWidth;

        int mouseY = height - Mouse.getEventY() * height / mc.displayHeight - 1;

        int centerX = width / 2;

        int viewLeft = centerX - VIEW_WIDTH / 2;

        // Only zoom when the mouse is over the 3D viewer.
        if (mouseX < viewLeft || mouseX > viewLeft + VIEW_WIDTH || mouseY < viewTop || mouseY > viewTop + viewHeight) {

            return;
        }

        if (wheel > 0) {
            scenePreview.zoomIn();
        } else {
            scenePreview.zoomOut();
        }
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) {

        if (!isConnected()) {
            // IDs are upper case, so type or paste in any case.
            if (idField.textboxKeyTyped(Character.toUpperCase(typedChar), keyCode)) {
                return;
            }
            if ((keyCode == Keyboard.KEY_RETURN || keyCode == Keyboard.KEY_NUMPADENTER) && idField.isFocused()) {
                actionPerformed(connectButton);
                return;
            }
            super.keyTyped(typedChar, keyCode);
            return;
        }

        // Allow normal coordinate editing first.
        if (xField.textboxKeyTyped(typedChar, keyCode)) {
            return;
        }

        if (zField.textboxKeyTyped(typedChar, keyCode)) {
            return;
        }

        // WASD camera controls.
        switch (keyCode) {

            case Keyboard.KEY_A:
                scenePreview.rotateLeft();
                return;

            case Keyboard.KEY_D:
                scenePreview.rotateRight();
                return;

            case Keyboard.KEY_W:
                scenePreview.tiltUp();
                return;

            case Keyboard.KEY_S:
                scenePreview.tiltDown();
                return;

            default:
                super.keyTyped(typedChar, keyCode);
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) {

        if (isConnected()) {
            if (mouseButton == 0 && scenePreview.hasRenderer() && isInsideScene(mouseX, mouseY)) {

                draggingScene = true;

                lastDragX = mouseX;
                lastDragY = mouseY;
            }

            xField.mouseClicked(mouseX, mouseY, mouseButton);
            zField.mouseClicked(mouseX, mouseY, mouseButton);
        } else {
            idField.mouseClicked(mouseX, mouseY, mouseButton);
        }

        super.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {

        if (draggingScene && clickedMouseButton == 0) {

            int deltaX = mouseX - lastDragX;
            int deltaY = mouseY - lastDragY;

            scenePreview.dragCamera(deltaX, deltaY);

            lastDragX = mouseX;
            lastDragY = mouseY;
        }

        super.mouseClickMove(mouseX, mouseY, clickedMouseButton, timeSinceLastClick);
    }

    @Override
    protected void mouseMovedOrUp(int mouseX, int mouseY, int state) {

        if (state == 0) {
            draggingScene = false;
        }

        super.mouseMovedOrUp(mouseX, mouseY, state);
    }

    @Override
    public void updateScreen() {

        idField.updateCursorCounter();
        xField.updateCursorCounter();
        zField.updateCursorCounter();

        refreshLinkStatus();
        refreshScanData();
    }

    private void drawTerrainView(int mouseX, int mouseY, int centerX, int viewLeft) {

        if (!isConnected()) {

            drawCenteredString(fontRendererObj, "No satellite connected", centerX, viewTop + viewHeight / 2 - 12, 0xFFFFFFFF);
            drawCenteredString(
                fontRendererObj,
                "Enter the ID of a launched satellite below.",
                centerX,
                viewTop + viewHeight / 2 + 2,
                0xFFAAAAAA);

            return;
        }

        drawString(
            fontRendererObj,
            SatelliteLinkStatusMessage.linkedId,
            viewLeft + 5,
            viewTop + viewHeight - 12,
            0xFF88FF88);

        if (cachedScanData == null) {

            drawCenteredString(fontRendererObj, "No scan data loaded", centerX, viewTop + viewHeight / 2 - 4, 0xFFFFFFFF);

            return;
        }

        if (!scenePreview.hasRenderer()) {

            drawCenteredString(fontRendererObj, "No blocks available to render", centerX, viewTop + viewHeight / 2 - 4, 0xFFFFFFFF);

            return;
        }

        // ImmediateWorldSceneRenderer 1.4.21 argument order:
        // mouseX, mouseY, left, top, right, bottom

        scenePreview.render(viewLeft, viewTop, VIEW_WIDTH, viewHeight, mouseX, mouseY);

        drawString(
            fontRendererObj,
            "Blocks: " + scenePreview.getLoadedBlockCount(),
            viewLeft + 5,
            viewTop + 5,
            0xFFFFFFFF);

        drawString(fontRendererObj, scenePreview.getLayerLabel(), viewLeft + 205, viewTop + 5, 0xFFFFFFFF);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {

        refreshScanData();

        drawDefaultBackground();

        int centerX = width / 2;

        int viewLeft = centerX - VIEW_WIDTH / 2;

        drawCenteredString(fontRendererObj, "Satellite Reconnaissance", centerX, viewTop - 12, 0xFFFFFF);

        drawRect(viewLeft - 2, viewTop - 2, viewLeft + VIEW_WIDTH + 2, viewTop + viewHeight + 2, 0xFF888888);

        drawRect(viewLeft, viewTop, viewLeft + VIEW_WIDTH, viewTop + viewHeight, 0xFF000000);

        drawTerrainView(mouseX, mouseY, centerX, viewLeft);

        if (isConnected()) {
            drawString(fontRendererObj, "Target X:", centerX - 100, viewTop + viewHeight + 48, 0xFFFFFF);
            drawString(fontRendererObj, "Target Z:", centerX + 5, viewTop + viewHeight + 48, 0xFFFFFF);
            xField.drawTextBox();
            zField.drawTextBox();
        } else {
            drawString(fontRendererObj, "Satellite ID:", centerX - 100, viewTop + viewHeight + 48, 0xFFFFFF);
            idField.drawTextBox();
        }

        drawCenteredString(fontRendererObj, status, centerX, viewTop + viewHeight + 107, 0xFFFFFF);

        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
