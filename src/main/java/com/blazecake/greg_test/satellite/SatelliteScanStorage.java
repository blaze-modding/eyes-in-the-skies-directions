package com.blazecake.greg_test.satellite;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

public class SatelliteScanStorage {

    public static void save(SatelliteScanData data, File file) throws IOException {

        NBTTagCompound root = createTag(data);

        File parent = file.getParentFile();

        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            throw new IOException("Could not create scan storage directory");
        }

        try (FileOutputStream output = new FileOutputStream(file)) {
            CompressedStreamTools.writeCompressed(root, output);
        }
    }

    public static SatelliteScanData load(File file) throws IOException {

        NBTTagCompound root;

        try (FileInputStream input = new FileInputStream(file)) {
            root = CompressedStreamTools.readCompressed(input);
        }

        return readData(root);
    }

    public static byte[] toBytes(SatelliteScanData data) throws IOException {

        NBTTagCompound root = createTag(data);

        ByteArrayOutputStream output = new ByteArrayOutputStream();

        CompressedStreamTools.writeCompressed(root, output);

        return output.toByteArray();
    }

    public static SatelliteScanData fromBytes(byte[] bytes) throws IOException {

        if (bytes == null || bytes.length == 0) {
            throw new IOException("Scan data is empty");
        }

        try (ByteArrayInputStream input = new ByteArrayInputStream(bytes)) {

            NBTTagCompound root = CompressedStreamTools.readCompressed(input);

            return readData(root);
        }
    }

    private static NBTTagCompound createTag(SatelliteScanData data) {

        NBTTagCompound root = new NBTTagCompound();

        root.setInteger("targetX", data.getTargetX());
        root.setInteger("targetZ", data.getTargetZ());
        root.setInteger("dimensionId", data.getDimensionId());

        NBTTagList blocks = new NBTTagList();

        for (SatelliteScanData.ScannedBlock block : data.getBlocks()) {

            NBTTagCompound entry = new NBTTagCompound();

            entry.setInteger("offsetX", block.getOffsetX());
            entry.setInteger("y", block.getY());
            entry.setInteger("offsetZ", block.getOffsetZ());
            entry.setString("registryName", block.getRegistryName());
            entry.setInteger("metadata", block.getMetadata());

            blocks.appendTag(entry);
        }

        root.setTag("blocks", blocks);

        return root;
    }

    private static SatelliteScanData readData(NBTTagCompound root) {

        SatelliteScanData data = new SatelliteScanData(
            root.getInteger("targetX"),
            root.getInteger("targetZ"),
            root.getInteger("dimensionId"));

        NBTTagList blocks = root.getTagList("blocks", 10);

        for (int i = 0; i < blocks.tagCount(); i++) {

            NBTTagCompound entry = blocks.getCompoundTagAt(i);

            data.addBlock(
                entry.getInteger("offsetX"),
                entry.getInteger("y"),
                entry.getInteger("offsetZ"),
                entry.getString("registryName"),
                entry.getInteger("metadata"));
        }

        return data;
    }
}
