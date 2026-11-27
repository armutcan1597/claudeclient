package com.claudeclient.gui;

import com.claudeclient.core.Config;
import com.claudeclient.core.Module;
import com.claudeclient.core.ModuleManager;
import com.claudeclient.core.Setting;
import com.claudeclient.core.Theme;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

public class ClickGui extends GuiScreen {
    private static final String[] CATEGORIES = {"HUD", "Gorsel", "Araclar"};
    private static final int W = 360, H = 220, ROW = 20;
    private static String category = "HUD";

    private Module selected;
    private boolean binding;
    private Setting dragging;
    private int listScroll, settingScroll, left, top;

    private List<Module> visible() {
        List<Module> list = new ArrayList<Module>();
        for (Module m : ModuleManager.MODULES) if (m.category.equals(category)) list.add(m);
        return list;
    }

    private static boolean inside(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private void text(String s, int x, int y, int color) {
        fontRendererObj.drawStringWithShadow(s, x, y, color);
    }

    @Override
    public void drawScreen(int mx, int my, float partialTicks) {
        left = (width - W) / 2;
        top = (height - H) / 2;
        drawRect(0, 0, width, height, 0x80000000);
        drawRect(left, top, left + W, top + H, Theme.BACKGROUND);
        drawRect(left, top, left + W, top + 2, Theme.ACCENT);
        text("Claude Client", left + 10, top + 10, Theme.ACCENT);

        for (int i = 0; i < CATEGORIES.length; i++) {
            int x = left + 100 + i * 55;
            drawRect(x, top + 6, x + 51, top + 22, CATEGORIES[i].equals(category) ? Theme.ACCENT_DARK : Theme.CARD);
            text(CATEGORIES[i], x + 6, top + 10, Theme.TEXT);
        }
        drawRect(left + W - 82, top + 6, left + W - 8, top + 22, Theme.CARD);
        text("HUD duzenle", left + W - 77, top + 10, Theme.TEXT);

        drawRect(left + 6, top + 28, left + 176, top + H - 6, Theme.PANEL);
        List<Module> list = visible();
        for (int i = listScroll; i < list.size() && i - listScroll < 9; i++) {
            Module m = list.get(i);
            int y = top + 31 + (i - listScroll) * ROW;
            boolean hover = inside(mx, my, left + 9, y, 164, ROW - 2);
            drawRect(left + 9, y, left + 173, y + ROW - 2, hover || m == selected ? Theme.CARD_HOVER : Theme.CARD);
            text(m.name, left + 14, y + 5, m.isEnabled() ? Theme.TEXT : Theme.MUTED);
            drawRect(left + 155, y + 5, left + 168, y + 13, m.isEnabled() ? Theme.ACCENT : 0xFF55524B);
        }

        drawRect(left + 182, top + 28, left + W - 6, top + H - 6, Theme.PANEL);
        if (selected == null) {
            text("Sol tik: ac / kapat", left + 190, top + 38, Theme.MUTED);
            text("Sag tik: ayarlar", left + 190, top + 50, Theme.MUTED);
        } else {
            text(selected.name, left + 190, top + 34, Theme.ACCENT);
            fontRendererObj.drawSplitString(selected.description, left + 190, top + 46, 164, Theme.MUTED);
            String keyName = selected.key == 0 ? "Yok" : Keyboard.getKeyName(selected.key);
            drawRect(left + 188, top + 76, left + W - 12, top + 92, Theme.CARD);
            text(binding ? "Tusa bas (ESC: sil)" : "Tus: " + keyName, left + 193, top + 80, Theme.TEXT);
            for (int i = settingScroll; i < selected.settings.size() && i - settingScroll < 5; i++) {
                Setting s = selected.settings.get(i);
                int y = top + 96 + (i - settingScroll) * ROW;
                drawRect(left + 188, y, left + W - 12, y + ROW - 2, Theme.CARD);
                if (s == dragging) s.setNumber(s.min + (mx - (left + 188)) / 160.0 * (s.max - s.min));
                String value;
                if (s.type == Setting.Type.BOOL) value = s.bool ? "Acik" : "Kapali";
                else if (s.type == Setting.Type.MODE) value = s.modeName();
                else {
                    value = String.format("%.2f", s.number);
                    int fill = (int) ((s.number - s.min) / (s.max - s.min) * 160);
                    drawRect(left + 188, y + ROW - 4, left + 188 + fill, y + ROW - 2, Theme.ACCENT);
                }
                value = fontRendererObj.trimStringToWidth(value, 150 - fontRendererObj.getStringWidth(s.name));
                text(s.name, left + 193, y + 5, Theme.TEXT);
                text(value, left + W - 17 - fontRendererObj.getStringWidth(value), y + 5, Theme.ACCENT);
            }
        }
        super.drawScreen(mx, my, partialTicks);
    }

    @Override
    protected void mouseClicked(int mx, int my, int button) throws IOException {
        for (int i = 0; i < CATEGORIES.length; i++) {
            if (inside(mx, my, left + 100 + i * 55, top + 6, 51, 16)) {
                category = CATEGORIES[i];
                selected = null;
                binding = false;
                listScroll = 0;
                return;
            }
        }
        if (inside(mx, my, left + W - 82, top + 6, 74, 16)) {
            mc.displayGuiScreen(new HudEditor());
            return;
        }
        List<Module> list = visible();
        for (int i = listScroll; i < list.size() && i - listScroll < 9; i++) {
            if (inside(mx, my, left + 9, top + 31 + (i - listScroll) * ROW, 164, ROW - 2)) {
                if (button == 0) list.get(i).toggle();
                selected = list.get(i);
                binding = false;
                settingScroll = 0;
                return;
            }
        }
        if (selected == null) return;
        if (inside(mx, my, left + 188, top + 76, 160, 16)) {
            binding = true;
            return;
        }
        for (int i = settingScroll; i < selected.settings.size() && i - settingScroll < 5; i++) {
            if (inside(mx, my, left + 188, top + 96 + (i - settingScroll) * ROW, 160, ROW - 2)) {
                Setting s = selected.settings.get(i);
                if (s.type == Setting.Type.BOOL) s.bool = !s.bool;
                else if (s.type == Setting.Type.MODE) s.setMode((s.mode + 1) % s.modes.length);
                else dragging = s;
                return;
            }
        }
    }

    @Override
    protected void mouseReleased(int mx, int my, int state) {
        dragging = null;
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel == 0) return;
        int step = wheel > 0 ? -1 : 1;
        int mx = Mouse.getEventX() * width / mc.displayWidth;
        if (mx < left + 180) {
            listScroll = Math.max(0, Math.min(Math.max(0, visible().size() - 9), listScroll + step));
        } else if (selected != null) {
            settingScroll = Math.max(0, Math.min(Math.max(0, selected.settings.size() - 5), settingScroll + step));
        }
    }

    @Override
    protected void keyTyped(char typed, int keyCode) throws IOException {
        if (binding && selected != null) {
            selected.key = keyCode == Keyboard.KEY_ESCAPE || keyCode == Keyboard.KEY_RSHIFT ? 0 : keyCode;
            binding = false;
            return;
        }
        super.keyTyped(typed, keyCode);
    }

    @Override
    public void onGuiClosed() { Config.save(); }

    @Override
    public boolean doesGuiPauseGame() { return false; }
}
