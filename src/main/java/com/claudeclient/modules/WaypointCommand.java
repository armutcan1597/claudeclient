package com.claudeclient.modules;

import net.minecraft.client.Minecraft;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.MathHelper;

public class WaypointCommand extends CommandBase {
    @Override public String getCommandName() { return "cwp"; }
    @Override public String getCommandUsage(ICommandSender sender) { return "/cwp add <isim> | remove <isim> | list"; }
    @Override public int getRequiredPermissionLevel() { return 0; }
    @Override public boolean canCommandSenderUseCommand(ICommandSender sender) { return true; }

    @Override
    public void processCommand(ICommandSender sender, String[] args) {
        Minecraft mc = Minecraft.getMinecraft();
        if (args.length == 2 && args[0].equalsIgnoreCase("add")) {
            WaypointStore.Point p = new WaypointStore.Point();
            p.name = args[1];
            p.world = WaypointStore.worldKey();
            p.dimension = mc.thePlayer.dimension;
            p.x = MathHelper.floor_double(mc.thePlayer.posX);
            p.y = MathHelper.floor_double(mc.thePlayer.posY);
            p.z = MathHelper.floor_double(mc.thePlayer.posZ);
            WaypointStore.all().add(p);
            WaypointStore.save();
            reply(sender, "Eklendi: " + p.name);
        } else if (args.length == 2 && args[0].equalsIgnoreCase("remove")) {
            boolean removed = false;
            for (WaypointStore.Point p : WaypointStore.current()) {
                if (p.name.equalsIgnoreCase(args[1])) removed |= WaypointStore.all().remove(p);
            }
            WaypointStore.save();
            reply(sender, removed ? "Silindi." : "Bulunamadi.");
        } else if (args.length == 1 && args[0].equalsIgnoreCase("list")) {
            for (WaypointStore.Point p : WaypointStore.current()) reply(sender, p.name + ": " + p.x + " " + p.y + " " + p.z);
        } else {
            reply(sender, getCommandUsage(sender));
        }
    }

    private static void reply(ICommandSender sender, String text) {
        sender.addChatMessage(new ChatComponentText("§6[Claude] §f" + text));
    }
}
