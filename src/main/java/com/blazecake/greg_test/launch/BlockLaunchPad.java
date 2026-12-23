package com.blazecake.greg_test.launch;

import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import com.blazecake.greg_test.MyMod;

import static com.blazecake.greg_test.MyMod.MODID;

public class BlockLaunchPad extends BlockContainer {

    public BlockLaunchPad() {
        super(Material.iron);
        setBlockName("launchPad");
        setBlockTextureName(MODID + ":launchPad"); // placeholder art
        setHardness(3.0F);
        setCreativeTab(MyMod.GREG_TEST_TAB);
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileEntityLaunchPad();
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
                                    float hitY, float hitZ) {
        if (!world.isRemote) {
            TileEntity tile = world.getTileEntity(x, y, z);
            if (tile instanceof TileEntityLaunchPad) {
                ((TileEntityLaunchPad) tile).tryStart(player);
            }
        }
        return true;
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        TileEntity tile = world.getTileEntity(x, y, z);
        // Give the satellite back if the pad is broken during a countdown.
        if (!world.isRemote && tile instanceof TileEntityLaunchPad && ((TileEntityLaunchPad) tile).isLaunching()) {
            world.spawnEntityInWorld(
                new EntityItem(world, x + 0.5, y + 1, z + 0.5, ItemSatellite.stackWithId(((TileEntityLaunchPad) tile).getSatelliteId())));
        }
        super.breakBlock(world, x, y, z, block, meta);
    }
}
