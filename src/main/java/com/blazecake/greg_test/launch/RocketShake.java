package com.blazecake.greg_test.launch;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Camera shake for players near a launching rocket. */
@SideOnly(Side.CLIENT)
public class RocketShake {

    private static final double RANGE = 90.0; // blocks
    private static final float MAX_ANGLE = 1.6F; // degrees at point-blank range

    private float intensity;
    private float smoothed;

    // Offsets applied this frame, so they can be removed afterwards.
    private float appliedYaw;
    private float appliedPitch;

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayer player = mc.thePlayer;
        float target = 0.0F;

        if (player != null && mc.theWorld != null) {
            for (Object object : mc.theWorld.loadedEntityList) {
                if (object instanceof EntityRocket && ((EntityRocket) object).isLaunched()) {
                    Entity rocket = (Entity) object;
                    double dx = player.posX - rocket.posX;
                    double dy = player.posY - rocket.posY;
                    double dz = player.posZ - rocket.posZ;
                    double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
                    double falloff = Math.max(0.0, 1.0 - distance / RANGE);
                    target = Math.max(target, (float) (falloff * falloff));
                }
            }
        }

        intensity = target;
    }

    @SubscribeEvent
    public void onRenderTick(TickEvent.RenderTickEvent event) {
        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        if (player == null) return;

        if (event.phase == TickEvent.Phase.START) {
            // Ease in and out so the shake doesn't snap on or off.
            smoothed += (intensity - smoothed) * 0.08F;
            if (smoothed < 0.002F) return;

            double time = System.currentTimeMillis() / 1000.0;
            float amount = MAX_ANGLE * smoothed;

            appliedYaw = amount * (float) (Math.sin(time * 37.0) + 0.6 * Math.sin(time * 91.0));
            appliedPitch = amount * (float) (Math.sin(time * 43.0 + 1.3) + 0.6 * Math.sin(time * 77.0));

            player.rotationYaw += appliedYaw;
            player.prevRotationYaw += appliedYaw;
            player.rotationPitch += appliedPitch;
            player.prevRotationPitch += appliedPitch;
        } else {
            // Take the shake back out so it never changes where you're really aiming.
            player.rotationYaw -= appliedYaw;
            player.prevRotationYaw -= appliedYaw;
            player.rotationPitch -= appliedPitch;
            player.prevRotationPitch -= appliedPitch;
            appliedYaw = 0.0F;
            appliedPitch = 0.0F;
        }
    }
}
