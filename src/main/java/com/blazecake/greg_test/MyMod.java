package com.blazecake.greg_test;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.blazecake.greg_test.gui.SatelliteGuiHandler;
import com.blazecake.greg_test.network.SatelliteNetwork;
import com.blazecake.greg_test.satellite.CommandSatelliteScan;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStartingEvent;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@Mod(
    modid = MyMod.MODID,
    version = MyMod.VERSION,
    name = "MyMod",
    acceptedMinecraftVersions = "",
    dependencies = "required-after:structurelib;")
public class MyMod {

    @cpw.mods.fml.common.SidedProxy(
        clientSide = "com.blazecake.greg_test.ClientProxy",
        serverSide = "com.blazecake.greg_test.CommonProxy")
    public static CommonProxy proxy;
    @Mod.Instance(MyMod.MODID)
    public static MyMod instance;

    public static final String MODID = "greg_test";
    public static final String VERSION = "1.0.0";
    public static final Logger LOG = LogManager.getLogger(MODID);

    public static Item gregTestItem;
    public static Item TitanitePlate;

    public static net.minecraft.block.Block gregTestBlock;
    public static net.minecraft.block.Block launchPadBlock;
    public static net.minecraft.block.Block sattelitecasingBlock;
    public static net.minecraft.block.Block satelliteBlock;
    public static net.minecraft.block.Block satelliteDishPanel;

    public static final CreativeTabs GREG_TEST_TAB = new CreativeTabs("greg_test") {

        @Override
        @SideOnly(Side.CLIENT)
        public Item getTabIconItem() {
            return Item.getItemFromBlock(MyMod.satelliteBlock);
        }
    };

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        proxy.preInit(event);
        SatelliteNetwork.registerMessages();
        // 1. Initialize and register the item properly
        gregTestItem = new Item().setUnlocalizedName("gregTestItem")
            .setTextureName(MODID + ":gregTestItem")
            .setCreativeTab(GREG_TEST_TAB);
        GameRegistry.registerItem(gregTestItem, "gregTestItem");

        TitanitePlate = new Item().setUnlocalizedName("TitanitePlate")
            .setTextureName(MODID + ":TitanitePlate")
            .setCreativeTab(GREG_TEST_TAB);
        GameRegistry.registerItem(TitanitePlate, "TitanitePLate");

        // 2. Initialize and register your custom multi-textured directional block class layout
        gregTestBlock = new MyDirectionalBlock().setBlockName("gregTestBlock")
            .setCreativeTab(GREG_TEST_TAB);
        GameRegistry.registerBlock(gregTestBlock, "gregTestBlock");

        sattelitecasingBlock = new net.minecraft.block.BlockObsidian().setBlockName("sattelitecasingBlock")
            .setBlockTextureName(MODID + ":sattelitecasingBlock")
            .setHardness(3.0F)
            .setResistance(5.0F)
            .setCreativeTab(GREG_TEST_TAB);
        GameRegistry.registerBlock(sattelitecasingBlock, "sattelitecasingBlock");

        // 3. Initialize and register your custom 3D model block layout
        // 3. Initialize and register your custom 3D model block layout
        satelliteBlock = new net.minecraft.block.BlockContainer(net.minecraft.block.material.Material.iron) {

            @Override
            public net.minecraft.tileentity.TileEntity createNewTileEntity(net.minecraft.world.World world, int meta) {
                return new TileEntitySatelliteComponent();
            }

            @Override
            public int getRenderType() {
                return -1; // Hides the vanilla cube so your 3D model can draw safely
            }

            @Override
            public boolean isOpaqueCube() {
                return false;
            }
            @Override
            public net.minecraft.item.Item getItemDropped(int meta, java.util.Random random, int fortune) {
                return net.minecraft.item.Item.getItemFromBlock(this);
            }

            @Override
            public boolean renderAsNormalBlock() {
                return false;
            }
        }.setBlockName("satelliteComponent")
            .setCreativeTab(GREG_TEST_TAB);
        cpw.mods.fml.common.registry.GameRegistry.registerBlock(satelliteBlock, "satelliteComponent");

        GameRegistry.registerTileEntity(TileEntitySatelliteComponent.class, "SatelliteComponent");


        satelliteDishPanel = new SatelliteDishPanel()
            .setBlockTextureName(MODID + ":satelliteDishPanel")
            .setHardness(3.0F)
            .setResistance(5.0F)
            .setCreativeTab(GREG_TEST_TAB);
        GameRegistry.registerBlock(satelliteDishPanel, "satelliteDishPanel");

        launchPadBlock = new LaunchPadBlock()
            .setBlockTextureName(MODID + ":Launchpad_Base")
            .setHardness(3.0F)
            .setResistance(5.0F)
            .setCreativeTab(GREG_TEST_TAB);
        GameRegistry.registerBlock(launchPadBlock, "LaunchPadBlock");


        LOG.info("Registered custom test item and block cleanly!");
        com.blazecake.greg_test.launch.LaunchContent.register();
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        proxy.init(event);
        NetworkRegistry.INSTANCE.registerGuiHandler(this, new SatelliteGuiHandler());
        GameRegistry.addRecipe(
            new net.minecraft.item.ItemStack(gregTestItem),
            "IAI",
            "IDI",
            "IAI",
            'I',
            net.minecraft.init.Blocks.ice,
            'A',
            net.minecraft.init.Items.iron_ingot,
            'D',
            net.minecraft.init.Items.diamond);


    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        proxy.postInit(event);
        SatelliteRecipes.register();
        // (Mod-interactivity goes here)
    }

    @Mod.EventHandler
    public void serverStarting(FMLServerStartingEvent event) {
        proxy.serverStarting(event);
        event.registerServerCommand(new CommandSatellites());
        event.registerServerCommand(new CommandSatelliteScan());
    }
}
