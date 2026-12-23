
package com.blazecake.greg_test.satellite;

import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.util.ChatComponentText;
import net.minecraft.world.World;

public class CommandSatelliteScan extends CommandBase {

    @Override
    public String getCommandName() {
        return "satellitescan";
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        return "/satellitescan <x> <z>";
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) {

        if (args.length != 2) {
            throw new WrongUsageException(getCommandUsage(sender));
        }

        int targetX;
        int targetZ;

        try {
            targetX = Integer.parseInt(args[0]);
            targetZ = Integer.parseInt(args[1]);
        } catch (NumberFormatException exception) {
            throw new WrongUsageException("Coordinates must be integers.");
        }

        World world = sender.getEntityWorld();

        try {
            SatelliteMissionManager.INSTANCE.startScan(world, targetX, targetZ);

            sender.addChatMessage(new ChatComponentText("Satellite scan started at X=" + targetX + ", Z=" + targetZ));

        } catch (IllegalStateException exception) {

            sender.addChatMessage(new ChatComponentText("Scan failed: " + exception.getMessage()));
        }
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }
}
