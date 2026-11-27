package com.claudeclient.gui;

import com.claudeclient.core.Config;
import com.claudeclient.core.HudModule;
import com.claudeclient.core.Module;
import com.claudeclient.core.ModuleManager;
import com.claudeclient.core.Theme;
import java.io.IOException;
import net.minecraft.client.gui.GuiScreen;

public class HudEditor extends GuiScreen {
    private HudModule dragging;
    private int offsetX, offsetY;

    @Override
    public void drawScreen(int mx, int my, float partialTicks) {
        drawRect(0, 0, width, height, 0x60000000);
        drawCenteredString(fontRendererObj, "Ogeleri surukle - ESC ile kaydet", width / 2, height / 2, Theme.ACCENT);
        if (dragging != null) {
            dragging.x = Math.max(0, Math.min(width - dragging.width, mx - offsetX));
            dragging.y = Math.max(0, Math.min(height - dragging.height, my - offsetY));
        }
        for (Module m : ModuleManager.MODULES) {
            if (m.isEnabled() && m instanceof HudModule) {
                HudModule h = (HudModule) m;
                h.render(true);
                drawHorizontalLine(h.x, h.x + h.width, h.y - 1, Theme.ACCENT);
                drawHorizontalLine(h.x, h.x + h.width, h.y + h.height, Theme.ACCENT);
            }
        }
    }

    @Override
    protected void mouseClicked(int mx, int my, int button) throws IOException {
        for (Module m : ModuleManager.MODULES) {
            if (!m.isEnabled() || !(m instanceof HudModule)) continue;
            HudModule h = (HudModule) m;
            if (mx >= h.x && mx <= h.x + h.width && my >= h.y && my <= h.y + h.height) {
                dragging = h;
                offsetX = mx - h.x;
                offsetY = my - h.y;
            }
        }
    }

    @Override
    protected void mouseReleased(int mx, int my, int state) { dragging = null; }

    @Override
    public void onGuiClosed() { Config.save(); }

    @Override
    public boolean doesGuiPauseGame() { return false; }
}
