package com.blazecake.greg_test;

import net.minecraft.block.BlockObsidian;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import com.blazecake.greg_test.gui.SatelliteGuiHandler;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class MyDirectionalBlock extends BlockObsidian {

    @SideOnly(Side.CLIENT)
    private IIcon textureSide;
    @SideOnly(Side.CLIENT)
    private IIcon textureFront;

    public MyDirectionalBlock() {
        super();
        this.setHardness(3.0F);
        this.setResistance(5.0F);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister iconRegister) {
        // Matches your exact camelCase file names on your sidebar layout
        this.textureSide = iconRegister.registerIcon(MyMod.MODID + ":gregTestBlock_side");
        this.textureFront = iconRegister.registerIcon(MyMod.MODID + ":gregTestBlock_front");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int metadata) {
        // If metadata is 0 (like in the creative inventory slot), face 3 (South) serves as the front
        if (metadata == 0 && side == 3) {
            return this.textureFront;
        }

        // Dynamically matches the face to the stored placement metadata angle
        return side == metadata ? this.textureFront : this.textureSide;
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase player, ItemStack itemStack) {
        // Calculates the direction the player is looking (0 to 3)
        int facing = MathHelper.floor_double((double) (player.rotationYaw * 4.0F / 360.0F) + 0.5D) & 3;

        // 2 = North, 3 = South, 4 = West, 5 = East
        // Flag 2 tells Minecraft to instantly update the client-side visual rendering
        if (facing == 0) world.setBlockMetadataWithNotify(x, y, z, 2, 2);
        if (facing == 1) world.setBlockMetadataWithNotify(x, y, z, 5, 2);
        if (facing == 2) world.setBlockMetadataWithNotify(x, y, z, 3, 2);
        if (facing == 3) world.setBlockMetadataWithNotify(x, y, z, 4, 2);
    }

    @Override
    public void onBlockAdded(World world, int x, int y, int z) {
        super.onBlockAdded(world, x, y, z);

        if (!world.isRemote) {
            // Only set default orientation if it hasn't been explicitly assigned by placement yet (metadata == 0)
            if (world.getBlockMetadata(x, y, z) == 0) {
                int n = world.isBlockNormalCubeDefault(x, y, z - 1, false) ? 1 : 0;
                int s = world.isBlockNormalCubeDefault(x, y, z + 1, false) ? 1 : 0;
                int w = world.isBlockNormalCubeDefault(x - 1, y, z, false) ? 1 : 0;
                int e = world.isBlockNormalCubeDefault(x + 1, y, z, false) ? 1 : 0;
                int metadata = 3; // Default South

                if (n != 0 && s == 0) metadata = 3;
                if (s != 0 && n == 0) metadata = 2;
                if (e != 0 && w == 0) metadata = 4;
                if (w != 0 && e == 0) metadata = 5;

                world.setBlockMetadataWithNotify(x, y, z, metadata, 2);
            }
        }
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, net.minecraft.entity.player.EntityPlayer player,
        int side, float hitX, float hitY, float hitZ) {
        if (world.isRemote) {
            return true;
        }

        boolean foundationValid = SatelliteDishStructure.checkFoundation(world, x, y, z);

        boolean supportsValid = SatelliteDishStructure.checkSupports(world, x, y, z);

        // The reflector's highest layer is 10 blocks above the foundation.
        boolean reflectorValid = SatelliteDishStructure.checkReflector(world, x, y + 10, z);

        if (foundationValid) {
            player.addChatMessage(new net.minecraft.util.ChatComponentText("Satellite Dish Foundation: VALID"));
        } else {
            player.addChatMessage(new net.minecraft.util.ChatComponentText("Satellite Dish Foundation: INVALID"));
        }

        if (supportsValid) {
            player.addChatMessage(new net.minecraft.util.ChatComponentText("Satellite Dish Supports: VALID"));
        } else {
            player.addChatMessage(new net.minecraft.util.ChatComponentText("Dish Supports: INVALID"));
        }

        if (reflectorValid) {
            player.addChatMessage(new net.minecraft.util.ChatComponentText("Satellite Dish Reflectors: VALID"));
        } else {
            player.addChatMessage(new net.minecraft.util.ChatComponentText("Dish Reflectors: INVALID"));
        }
        if (foundationValid && supportsValid && reflectorValid) {
            player.openGui(MyMod.instance, SatelliteGuiHandler.SATELLITE_RECON_GUI, world, x, y, z);
        }
        return true;
    }
}
