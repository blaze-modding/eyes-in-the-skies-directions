package com.blazecake.greg_test;

import com.blazecake.greg_test.launch.SatelliteOrbitData;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ChatComponentText;
import net.minecraft.world.World;

import java.util.List;
import java.util.UUID;

public class CommandSatellites extends CommandBase {

    @Override
    public String getCommandName() {
        return "satellites";
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        return "/satellites";
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) {
        World world = sender.getEntityWorld();
        SatelliteOrbitData data = SatelliteOrbitData.get(world);
        List<String> ids = data.listIds();

        if (ids.isEmpty()) {
            sender.addChatMessage(new ChatComponentText("No satellites are in orbit."));
            return;
        }

        sender.addChatMessage(new ChatComponentText(ids.size() + " satellite(s) in orbit:"));

        for (String id : ids) {
            String owner = data.getOwner(id);
            try {
                EntityPlayer online = world.func_152378_a(UUID.fromString(owner));
                if (online != null) owner = online.getCommandSenderName();
            } catch (IllegalArgumentException ignored) {
                // keep the raw owner text
            }

            sender.addChatMessage(
                new ChatComponentText(
                    id + "  owner: " + owner + "  dim " + data.getDimension(id)
                        + "  looking at " + data.getX(id) + ", " + data.getZ(id)));
        }
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }
}
