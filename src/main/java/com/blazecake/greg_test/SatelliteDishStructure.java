
package com.blazecake.greg_test;

import net.minecraft.block.Block;
import net.minecraft.world.World;

public class SatelliteDishStructure {

    private static final String[][] REFLECTOR_LAYERS = {
        // Y = 0 (bottom)
        { "...........", "...........", "...........", "...........", "....###....", "....###....", "....###....",
            "...........", "...........", "...........", "..........." },

        // Y = 1
        { "...........", "...........", ".....#.....", "....###....", "...#...#...", "..##.F.##..", "...#...#...",
            "....###....", ".....#.....", "...........", "..........." },

        // Y = 2
        { "...........", "....###....", "...##.##...", "..##...##..", ".##.....##.", ".#.......#.", ".##.....##.",
            "..##...##..", "...##.##...", "....###....", "..........." },

        // Y = 3
        { "....###....", "...#...#...", "..#.....#..", ".#.......#.", "#.........#", "#.........#", "#.........#",
            ".#.......#.", "..#.....#..", "...#...#...", "....###...." },

        // Y = 4 (top)
        { "....###....", "..##...##..", ".#.......#.", ".#.......#.", "#.........#", "#.........#", "#.........#",
            ".#.......#.", ".#.......#.", "..##...##..", "....###...." } };

    public static boolean checkReflector(World world, int centerX, int centerY, int centerZ) {

        Block panel = MyMod.satelliteDishPanel;
        Block feedhorn = MyMod.satelliteBlock;

        System.out.println("Reflector check origin: X=" + centerX + " Y=" + centerY + " Z=" + centerZ);
        if (panel == null || feedhorn == null) {
            return false;
        }

        for (int y = 0; y < REFLECTOR_LAYERS.length; y++) {
            for (int z = 0; z < 11; z++) {
                for (int x = 0; x < 11; x++) {

                    char position = REFLECTOR_LAYERS[y][z].charAt(x);

                    int worldX = centerX + x - 5;
                    int worldY = centerY + y - 4;
                    int worldZ = centerZ + z - 5;

                    Block actual = world.getBlock(worldX, worldY, worldZ);

                    if (position == '#' && actual != panel) {
                        System.out.println(
                            "Reflector PANEL mismatch at X=" + x
                                + " Y="
                                + y
                                + " Z="
                                + z
                                + " | World X="
                                + worldX
                                + " Y="
                                + worldY
                                + " Z="
                                + worldZ
                                + " | Expected: "
                                + Block.blockRegistry.getNameForObject(panel)
                                + " | Found: "
                                + Block.blockRegistry.getNameForObject(actual));
                        return false;
                    }
                    if (position == '#' && actual != panel) {
                        System.out.println("Reflector PANEL mismatch at X=" + x + " Y=" + y + " Z=" + z);
                        return false;
                    }

                    if (position == 'F' && actual != feedhorn) {
                        System.out.println("Reflector FEEDHORN mismatch at X=" + x + " Y=" + y + " Z=" + z);
                        return false;
                    }
                }
            }
        }

        return true;
    }

    public static boolean checkSupports(World world, int centerX, int baseY, int centerZ) {

        System.out.println("[Satellite] Checking supports at X=" + centerX + " Y=" + baseY + " Z=" + centerZ);

        if (gregtech.api.GregTechAPI.sBlockFrames == null) {
            System.out.println("[Satellite] ERROR: GregTech frame block is null!");
            return false;
        }

        for (int xOffset = -1; xOffset <= 1; xOffset += 2) {
            for (int zOffset = -1; zOffset <= 1; zOffset += 2) {

                for (int yOffset = 1; yOffset <= 5; yOffset++) {

                    int worldX = centerX + xOffset;
                    int worldY = baseY + yOffset;
                    int worldZ = centerZ + zOffset;

                    Block actual = world.getBlock(worldX, worldY, worldZ);

                    int metadata = world.getBlockMetadata(worldX, worldY, worldZ);

                    if (actual != gregtech.api.GregTechAPI.sBlockFrames) {

                        System.out.println(
                            "[Satellite] WRONG FRAME BLOCK at " + worldX
                                + ", "
                                + worldY
                                + ", "
                                + worldZ
                                + " | Expected: "
                                + Block.blockRegistry.getNameForObject(gregtech.api.GregTechAPI.sBlockFrames)
                                + " | Found: "
                                + Block.blockRegistry.getNameForObject(actual)
                                + " | Metadata: "
                                + metadata);

                        return false;
                    }

                    gregtech.api.enums.Materials material = gregtech.common.blocks.BlockFrameBox.getMaterial(metadata);

                    if (material != gregtech.api.enums.Materials.TungstenSteel) {

                        System.out.println(
                            "[Satellite] WRONG FRAME MATERIAL at " + worldX
                                + ", "
                                + worldY
                                + ", "
                                + worldZ
                                + " | Found: "
                                + material
                                + " | Metadata: "
                                + metadata);

                        return false;
                    }
                }
            }
        }

        System.out.println("[Satellite] All 20 support blocks VALID!");

        return true;
    }

    public static boolean checkFoundation(World world, int centerX, int baseY, int centerZ) {

        if (MyMod.sattelitecasingBlock == null || MyMod.gregTestBlock == null) {
            return false;
        }

        for (int xOffset = -1; xOffset <= 1; xOffset++) {
            for (int zOffset = -1; zOffset <= 1; zOffset++) {

                int worldX = centerX + xOffset;
                int worldZ = centerZ + zOffset;

                Block expectedBlock;

                if (xOffset == 0 && zOffset == 0) {
                    expectedBlock = MyMod.gregTestBlock;
                } else {
                    expectedBlock = MyMod.sattelitecasingBlock;
                }

                boolean isHatch = (xOffset != 0 || zOffset != 0)
                    && com.blazecake.greg_test.satellite.SatellitePower.getHatch(world, worldX, baseY, worldZ) != null;

                if (world.getBlock(worldX, baseY, worldZ) != expectedBlock && !isHatch) {
                    return false;
                }
            }
        }

        return true;
    }
}
