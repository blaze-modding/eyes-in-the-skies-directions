package com.blazecake.greg_test.launch;

import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

import com.blazecake.greg_test.MyMod;
import com.blazecake.greg_test.satellite.SatelliteId;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class ItemSatellite extends Item {

    private static final String TAG = "satelliteId";

    public ItemSatellite() {
        setUnlocalizedName("surveillanceSatellite");
        setTextureName("minecraft:nether_star"); // placeholder art
        setMaxStackSize(1);
        setCreativeTab(MyMod.GREG_TEST_TAB);
    }

    public static String getId(ItemStack stack) {
        if (stack == null || !stack.hasTagCompound()) return "";
        return stack.getTagCompound()
            .getString(TAG);
    }

    /** Gives the stack an ID if it doesn't have one yet, and returns the ID. */
    public static String ensureId(ItemStack stack) {
        String id = getId(stack);
        if (id.isEmpty()) {
            id = SatelliteId.generate();
            if (!stack.hasTagCompound()) stack.setTagCompound(new NBTTagCompound());
            stack.getTagCompound()
                .setString(TAG, id);
        }
        return id;
    }

    public static ItemStack stackWithId(String id) {
        ItemStack stack = new ItemStack(LaunchContent.satellite);
        stack.setTagCompound(new NBTTagCompound());
        stack.getTagCompound()
            .setString(TAG, id);
        return stack;
    }

    @Override
    public void onCreated(ItemStack stack, World world, EntityPlayer player) {
        if (!world.isRemote) ensureId(stack);
    }

    @Override
    public void onUpdate(ItemStack stack, World world, Entity holder, int slot, boolean selected) {
        if (!world.isRemote) ensureId(stack);
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
        String id = getId(stack);
        lines.add(id.isEmpty() ? "ID: assigned when picked up" : "ID: " + id);
        lines.add("Enter this ID in a Satellite Dish after launch.");
    }
}
