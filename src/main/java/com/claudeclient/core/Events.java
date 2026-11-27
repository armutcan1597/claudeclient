package com.claudeclient.core;

import com.claudeclient.gui.ClickGui;
import com.claudeclient.gui.HudEditor;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import org.lwjgl.input.Keyboard;

public class Events {
    private final Minecraft mc = Minecraft.getMinecraft();

    @SubscribeEvent
    public void onKey(InputEvent.KeyInputEvent event) {
        if (!Keyboard.getEventKeyState() || mc.currentScreen != null) return;
        int key = Keyboard.getEventKey();
        if (key == Keyboard.KEY_NONE) return;
        if (key == Keyboard.KEY_RSHIFT) {
            mc.displayGuiScreen(new ClickGui());
            return;
        }
        for (Module m : ModuleManager.MODULES) {
            if (m.key == key) {
                m.toggle();
                Config.save();
            }
        }
    }

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Post event) {
        if (event.type != RenderGameOverlayEvent.ElementType.ALL) return;
        if (mc.thePlayer == null || mc.gameSettings.showDebugInfo || mc.currentScreen instanceof HudEditor) return;
        for (Module m : ModuleManager.MODULES) {
            if (m.isEnabled() && m instanceof HudModule) ((HudModule) m).render(false);
        }
    }
}
