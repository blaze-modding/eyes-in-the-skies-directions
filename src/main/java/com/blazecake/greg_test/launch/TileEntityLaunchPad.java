package com.blazecake.greg_test.launch;

import com.blazecake.greg_test.MyMod;
import com.blazecake.greg_test.satellite.SatellitePower;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChatComponentText;
import net.minecraft.world.WorldServer;

import java.util.List;
import java.util.UUID;

public class TileEntityLaunchPad extends TileEntity {

    // Platform half-width: 5 = 11x11
    private static final int PLATFORM_RADIUS = 5;

    private static final int COUNTDOWN_TICKS = 200;
    private static final long EU_PER_TICK = 480;

    private static Block platformBlock() {
        return MyMod.launchPadBlock;
    }

    private boolean payloadLoaded;
    private int ticksLeft;
    private String owner = "";
    private String satelliteId = "";
    private boolean warned;

    // Write-it-down confirmation (not saved).
    private String pendingId = "";
    private long pendingUntil;

    /** True while the pad holds a satellite (loaded, or waiting for liftoff). */
    public boolean isLaunching() {
        return payloadLoaded || ticksLeft > 0;
    }

    public String getSatelliteId() {
        return satelliteId;
    }

    private SatellitePower power() {
        return new SatellitePower(worldObj, xCoord, yCoord, zCoord, EU_PER_TICK, PLATFORM_RADIUS);
    }

    private boolean isPlatformValid() {
        for (int dx = -PLATFORM_RADIUS; dx <= PLATFORM_RADIUS; dx++) {
            for (int dz = -PLATFORM_RADIUS; dz <= PLATFORM_RADIUS; dz++) {
                if (dx == 0 && dz == 0) continue;
                if (worldObj.getBlock(xCoord + dx, yCoord, zCoord + dz) != platformBlock()
                    && SatellitePower.getHatch(worldObj, xCoord + dx, yCoord, zCoord + dz) == null) {
                    return false;
                }
            }
        }
        return true;
    }

    private void tellOwner(String message) {
        try {
            EntityPlayer player = worldObj.func_152378_a(UUID.fromString(owner));
            if (player != null) {
                player.addChatMessage(new ChatComponentText(message));
            }
        } catch (IllegalArgumentException ignored) {
            // no valid owner
        }
    }

    private EntityRocket findWaitingRocket() {
        List<?> rockets = worldObj.getEntitiesWithinAABB(
            EntityRocket.class,
            AxisAlignedBB.getBoundingBox(
                xCoord - 3,
                yCoord + 1,
                zCoord - 3,
                xCoord + 4,
                yCoord + 1 + RocketStructure.HEIGHT,
                zCoord + 4));

        for (Object object : rockets) {
            EntityRocket rocket = (EntityRocket) object;
            if (!rocket.isLaunched()) {
                return rocket;
            }
        }
        return null;
    }

    private EntityRocket spawnRocket() {
        EntityRocket rocket = new EntityRocket(worldObj, owner, satelliteId);
        rocket.setPosition(xCoord + 0.5, yCoord + 1, zCoord + 0.5);
        worldObj.spawnEntityInWorld(rocket);
        return rocket;
    }

    /** Right-click with a satellite loads it into the pad. It does NOT spawn the rocket. */
    public void tryStart(EntityPlayer player) {
        if (isLaunching()) {
            player.addChatMessage(new ChatComponentText("This pad already has a satellite loaded."));
            return;
        }
        if (player.getHeldItem() == null || player.getHeldItem()
            .getItem() != LaunchContent.satellite) {
            player.addChatMessage(new ChatComponentText("Right-click the pad while holding a satellite."));
            return;
        }

        String id = ItemSatellite.ensureId(player.getHeldItem());
        if (SatelliteOrbitData.get(worldObj)
            .exists(id)) {
            player.addChatMessage(new ChatComponentText("A satellite with this ID is already in orbit."));
            return;
        }

        long now = worldObj.getTotalWorldTime();
        if (!id.equals(pendingId) || now > pendingUntil) {
            pendingId = id;
            pendingUntil = now + 300; // 15 seconds
            player.addChatMessage(new ChatComponentText("Satellite ID: " + id));
            player.addChatMessage(
                new ChatComponentText(
                    "Write this ID down now. It can't be recovered after launch. Right-click again within 15 seconds to load it."));
            return;
        }
        pendingId = "";

        player.inventory.decrStackSize(player.inventory.currentItem, 1);
        player.inventoryContainer.detectAndSendChanges();
        owner = player.getUniqueID()
            .toString();
        satelliteId = id;
        payloadLoaded = true;
        warned = false;
        markDirty();
        player.addChatMessage(new ChatComponentText("Satellite loaded. Build the rocket on the pad to launch."));
    }

    /** Runs once a second while a satellite is loaded and no countdown is running. */
    private void checkAssembly() {
        // The rocket must be fully built from casings first. Nothing happens until it is.
        if (!RocketStructure.isFormed(worldObj, xCoord, yCoord, zCoord)) {
            warned = false;
            return;
        }

        String problem = null;
        if (!isPlatformValid()) {
            problem = "The platform around the pad is incomplete or missing an energy hatch.";
        } else if (worldObj.provider.hasNoSky
            || !worldObj.canBlockSeeTheSky(xCoord, yCoord + RocketStructure.HEIGHT + 1, zCoord)) {
            problem = "The rocket needs open sky above it.";
        } else if (!power().hasPower()) {
            problem = "The energy hatch needs to supply " + EU_PER_TICK + " EU/t.";
        }

        if (problem != null) {
            if (!warned) {
                warned = true;
                tellOwner(problem);
            }
            return;
        }

        warned = false;
        RocketStructure.consume(worldObj, xCoord, yCoord, zCoord);
        payloadLoaded = false;
        ticksLeft = COUNTDOWN_TICKS;
        markDirty();
        spawnRocket();
        tellOwner("Rocket assembled. Launch sequence started.");
    }

    @Override
    public void updateEntity() {
        if (worldObj.isRemote) return;

        if (ticksLeft == 0) {
            if (payloadLoaded && worldObj.getTotalWorldTime() % 20 == 0) {
                checkAssembly();
            }
            return;
        }

        // The countdown pauses while unpowered or obstructed.
        if (!worldObj.canBlockSeeTheSky(xCoord, yCoord + 1, zCoord) || !power().drain()) {
            return;
        }

        ticksLeft--;
        markDirty();

        WorldServer world = (WorldServer) worldObj;
        world.func_147487_a("largesmoke", xCoord + 0.5, yCoord + 1.2, zCoord + 0.5, 4, 0.8, 0.1, 0.8, 0.02);

        if (ticksLeft == 0) {
            EntityRocket rocket = findWaitingRocket();
            if (rocket == null) {
                rocket = spawnRocket();
            }
            rocket.setPayload(owner, satelliteId);
            rocket.launch();
            world.playSoundEffect(xCoord + 0.5, yCoord + 1, zCoord + 0.5, "fireworks.launch", 4.0F, 0.6F);
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setBoolean("payloadLoaded", payloadLoaded);
        tag.setInteger("ticksLeft", ticksLeft);
        tag.setString("owner", owner);
        tag.setString("satelliteId", satelliteId);
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        payloadLoaded = tag.getBoolean("payloadLoaded");
        ticksLeft = tag.getInteger("ticksLeft");
        owner = tag.getString("owner");
        satelliteId = tag.getString("satelliteId");
    }
}
