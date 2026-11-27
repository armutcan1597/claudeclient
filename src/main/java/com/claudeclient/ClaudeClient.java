package com.claudeclient;

import com.claudeclient.core.Config;
import com.claudeclient.core.Events;
import com.claudeclient.core.ModuleManager;
import com.claudeclient.modules.WaypointCommand;
import net.minecraftforge.client.ClientCommandHandler;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;

@Mod(modid = "claudeclient", name = "Claude Client", version = "1.0.0", clientSideOnly = true, acceptedMinecraftVersions = "[1.8.9]")
public class ClaudeClient {
    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        ModuleManager.init();
        Config.load();
        MinecraftForge.EVENT_BUS.register(new Events());
        ClientCommandHandler.instance.registerCommand(new WaypointCommand());
        Runtime.getRuntime().addShutdownHook(new Thread() {
            @Override public void run() { Config.save(); }
        });
    }
}
