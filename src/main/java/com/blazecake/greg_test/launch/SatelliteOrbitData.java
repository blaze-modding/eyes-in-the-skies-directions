package com.blazecake.greg_test.launch;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;

/** Satellites in orbit (by ID) and which dish is connected to which satellite. Saved with the world. */
public class SatelliteOrbitData extends WorldSavedData {

    private static final String NAME = "greg_test_satellites";

    private NBTTagCompound satellites = new NBTTagCompound();
    private NBTTagCompound links = new NBTTagCompound();

    public SatelliteOrbitData(String name) {
        super(name);
    }

    public static SatelliteOrbitData get(World world) {
        SatelliteOrbitData data = (SatelliteOrbitData) world.mapStorage.loadData(SatelliteOrbitData.class, NAME);
        if (data == null) {
            data = new SatelliteOrbitData(NAME);
            world.mapStorage.setData(NAME, data);
        }
        return data;
    }

    private static String dishKey(int dimension, int x, int y, int z) {
        return dimension + ":" + x + ":" + y + ":" + z;
    }

    // ---- satellites ----

    public java.util.List<String> listIds() {
        return new java.util.ArrayList<String>(satellites.func_150296_c());
    }

    public String getOwner(String id) {
        return satellites.getCompoundTag(id)
            .getString("owner");
    }
    public void registerSatellite(String id, String owner, int dimension, int x, int z) {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setString("owner", owner);
        tag.setInteger("dim", dimension);
        tag.setInteger("x", x);
        tag.setInteger("z", z);
        satellites.setTag(id, tag);
        markDirty();
    }

    public boolean exists(String id) {
        return satellites.hasKey(id);
    }

    public int getDimension(String id) {
        return satellites.getCompoundTag(id)
            .getInteger("dim");
    }

    public int getX(String id) {
        return satellites.getCompoundTag(id)
            .getInteger("x");
    }

    public int getZ(String id) {
        return satellites.getCompoundTag(id)
            .getInteger("z");
    }

    public void setLocation(String id, int x, int z) {
        if (!exists(id)) return;
        NBTTagCompound tag = satellites.getCompoundTag(id);
        tag.setInteger("x", x);
        tag.setInteger("z", z);
        markDirty();
    }

    // ---- dish links ----

    public void link(int dimension, int x, int y, int z, String id) {
        links.setString(dishKey(dimension, x, y, z), id);
        markDirty();
    }

    public void unlink(int dimension, int x, int y, int z) {
        links.removeTag(dishKey(dimension, x, y, z));
        markDirty();
    }

    /** The satellite ID connected to this dish, or null. */
    public String getLink(int dimension, int x, int y, int z) {
        String key = dishKey(dimension, x, y, z);
        if (!links.hasKey(key)) return null;
        String id = links.getString(key);
        return exists(id) ? id : null;
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        satellites = tag.getCompoundTag("satellites");
        links = tag.getCompoundTag("links");
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        tag.setTag("satellites", satellites);
        tag.setTag("links", links);
    }
}
