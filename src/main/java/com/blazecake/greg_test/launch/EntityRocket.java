package com.blazecake.greg_test.launch;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.UUID;

public class EntityRocket extends Entity {

    private static final int ORBIT_TICKS = 160;
    private static final int FLAME_PER_TICK = 40;
    private static final int SMOKE_PER_TICK = 20;
    private static final double PLUME_RADIUS = 2.4;

    private int clientTicks;
    private double clientStartY;

    private String owner = "";
    private int flight;
    private void spawnExhaust() {
        // Main flame jet: wide, fast, pointing down.
        for (int i = 0; i < FLAME_PER_TICK; i++) {
            double angle = rand.nextDouble() * Math.PI * 2;
            double radius = Math.sqrt(rand.nextDouble()) * PLUME_RADIUS;
            double cos = Math.cos(angle);
            double sin = Math.sin(angle);
            worldObj.spawnParticle(
                "flame",
                posX + cos * radius,
                posY + 0.5,
                posZ + sin * radius,
                cos * 0.1,
                -(0.6 + rand.nextDouble() * 0.8),
                sin * 0.1);
        }

        // Thick smoke trail behind it.
        for (int i = 0; i < SMOKE_PER_TICK; i++) {
            double angle = rand.nextDouble() * Math.PI * 2;
            double radius = rand.nextDouble() * (PLUME_RADIUS + 1.0);
            worldObj.spawnParticle(
                "largesmoke",
                posX + Math.cos(angle) * radius,
                posY - rand.nextDouble() * 3.0,
                posZ + Math.sin(angle) * radius,
                (rand.nextDouble() - 0.5) * 0.15,
                -0.2,
                (rand.nextDouble() - 0.5) * 0.15);
        }

        // Blast cloud spreading out along the ground for the first 6 seconds.
        if (clientTicks < 120) {
            int count = 30 - clientTicks / 6;
            for (int i = 0; i < count; i++) {
                double angle = rand.nextDouble() * Math.PI * 2;
                double speed = 0.3 + rand.nextDouble() * 0.5;
                worldObj.spawnParticle(
                    "cloud",
                    posX + Math.cos(angle) * 2.0,
                    clientStartY + 0.3,
                    posZ + Math.sin(angle) * 2.0,
                    Math.cos(angle) * speed,
                    0.02,
                    Math.sin(angle) * speed);
            }
        }
    }
    public void setPayload(String owner, String satelliteId) {
        this.owner = owner;
        this.satelliteId = satelliteId;
    }

    public EntityRocket(World world) {
        super(world);
        setSize(1.8F, 6.0F);
        renderDistanceWeight = 8.0D;
    }

    public EntityRocket(World world, String owner) {
        this(world);
        this.owner = owner;
    }

    @Override
    protected void entityInit() {
        dataWatcher.addObject(20, Byte.valueOf((byte) 0));
    }

    public boolean isLaunched() {
        return dataWatcher.getWatchableObjectByte(20) == 1;
    }

    public void launch() {
        dataWatcher.updateObject(20, Byte.valueOf((byte) 1));
    }

    @Override
    public void onUpdate() {
        super.onUpdate();

        if (worldObj.isRemote) {
            if (isLaunched()) {
                if (clientTicks == 0) {
                    clientStartY = posY;
                }
                clientTicks++;
                if (clientTicks == 1) {
                    worldObj.playSound(posX, posY, posZ, "greg_test:rocket_ignition", 8.0F, 1.0F, false);
                }
                if (clientTicks % 120 == 1) { // the rumble is 6 s long and loops seamlessly
                    worldObj.playSound(posX, posY, posZ, "greg_test:rocket_rumble", 6.0F, 1.0F, false);
                }
                spawnExhaust();
            }
            return;
        }

        if (!isLaunched()) {
            // Waiting on the pad: disappear if the pad is gone.
            if (ticksExisted % 20 == 0 && worldObj.getBlock(
                MathHelper.floor_double(posX),
                MathHelper.floor_double(posY) - 1,
                MathHelper.floor_double(posZ)) != LaunchContent.launchPad) {
                setDead();
            }
            return;
        }

        flight++;
        motionY = Math.min(2.0, flight * 0.02);
        setPosition(posX, posY + motionY, posZ);

        if (flight >= ORBIT_TICKS) {
            enterOrbit();
            setDead();
        }
    }

    private String satelliteId = "";

    public EntityRocket(World world, String owner, String satelliteId) {
        this(world);
        this.owner = owner;
        this.satelliteId = satelliteId;
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound tag) {
        owner = tag.getString("owner");
        satelliteId = tag.getString("satelliteId");
        flight = tag.getInteger("flight");
        if (tag.getBoolean("launched")) {
            launch();
        }
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound tag) {
        tag.setString("owner", owner);
        tag.setString("satelliteId", satelliteId);
        tag.setInteger("flight", flight);
        tag.setBoolean("launched", isLaunched());
    }

    private void enterOrbit() {
        if (satelliteId == null || satelliteId.isEmpty()) {
            System.out.println("[greg_test] Rocket reached orbit with no satellite ID.");
            return;
        }
        SatelliteOrbitData.get(worldObj)
            .registerSatellite(
                satelliteId,
                owner,
                worldObj.provider.dimensionId,
                MathHelper.floor_double(posX),
                MathHelper.floor_double(posZ));

        try {
            EntityPlayer player = worldObj.func_152378_a(UUID.fromString(owner));
            if (player != null) {
                player.addChatMessage(new ChatComponentText("Satellite is in orbit."));
            }
        } catch (IllegalArgumentException ignored) {
            // No valid owner stored.
        }
    }
}
