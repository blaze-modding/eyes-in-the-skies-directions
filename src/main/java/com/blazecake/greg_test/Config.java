
package com.blazecake.greg_test;

import java.io.File;

import net.minecraftforge.common.config.Configuration;

public class Config {

    public static String greeting = "Hello World";

    public static boolean forceLoadScanChunks = false;

    public static int scanEuPerTick = 480;
    public static int scanExtraEuPerKilometre = 120;
    public static int scanCooldownSeconds = 300;

    public static String[] hiddenBlocks = { "minecraft:stone", "minecraft:dirt", "minecraft:grass", "minecraft:sand",
        "minecraft:gravel", "minecraft:clay", "minecraft:bedrock", "minecraft:snow", "minecraft:snow_layer",
        "minecraft:ice", "minecraft:packed_ice", "minecraft:water", "minecraft:flowing_water", "minecraft:lava",
        "minecraft:flowing_lava" };

    public static void synchronizeConfiguration(File configFile) {
        Configuration configuration = new Configuration(configFile);

        greeting = configuration.getString("greeting", Configuration.CATEGORY_GENERAL, greeting, "How shall I greet?");

        forceLoadScanChunks = configuration.getBoolean(
            "forceLoadScanChunks",
            "reconnaissance",
            false,
            "Allow satellite scans to temporarily load chunks.");

        scanEuPerTick = configuration
            .getInt("scanEuPerTick", "reconnaissance", 480, 0, 1000000, "Base EU/t drawn while scanning.");

        scanExtraEuPerKilometre = configuration.getInt(
            "scanExtraEuPerKilometre",
            "reconnaissance",
            120,
            0,
            1000000,
            "Extra EU/t per 1000 blocks between dish and target.");

        scanCooldownSeconds = configuration
            .getInt("scanCooldownSeconds", "reconnaissance", 300, 0, 86400, "Cooldown per dish.");

        hiddenBlocks = configuration.getStringList(
            "hiddenBlocks",
            "reconnaissance",
            hiddenBlocks,
            "Blocks omitted from the satellite terrain display. Use registry names.");

        if (configuration.hasChanged()) {
            configuration.save();
        }
    }
}
