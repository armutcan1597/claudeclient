package com.claudeclient.core;

import net.minecraft.client.gui.Gui;

/** A movable on-screen element. */
public abstract class HudModule extends Module {
    public int x, y;
    public int width = 40, height = 13;
    public final Setting background = add(Setting.bool("Arka plan", true));
    public final Setting accentText = add(Setting.bool("Turuncu yazi", false));

    protected HudModule(String name, String description, int x, int y) {
        super(name, "HUD", description);
        this.x = x;
        this.y = y;
    }

    /** Draws at (x, y). When editing is true, show sample content if there is none. */
    public abstract void render(boolean editing);

    protected int color() { return accentText.bool ? Theme.ACCENT : Theme.TEXT; }

    protected void lines(String... text) {
        int w = 0;
        for (String s : text) w = Math.max(w, mc.fontRendererObj.getStringWidth(s));
        width = w + 8;
        height = text.length * 10 + 4;
        if (background.bool) {
            Gui.drawRect(x, y, x + width, y + height, Theme.HUD_BG);
            Gui.drawRect(x, y, x + 1, y + height, Theme.ACCENT);
        }
        for (int i = 0; i < text.length; i++) {
            mc.fontRendererObj.drawStringWithShadow(text[i], x + 4, y + 3 + i * 10, color());
        }
    }
}
