package com.claudeclient.core;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraftforge.common.MinecraftForge;

public abstract class Module {
    protected final Minecraft mc = Minecraft.getMinecraft();
    public final String name, description, category;
    public final List<Setting> settings = new ArrayList<Setting>();
    public int key = 0;
    private boolean enabled;

    protected Module(String name, String category, String description) {
        this.name = name;
        this.category = category;
        this.description = description;
    }

    protected Setting add(Setting s) { settings.add(s); return s; }

    public boolean isEnabled() { return enabled; }

    public void setEnabled(boolean value) {
        if (enabled == value) return;
        enabled = value;
        if (value) {
            MinecraftForge.EVENT_BUS.register(this);
            onEnable();
        } else {
            MinecraftForge.EVENT_BUS.unregister(this);
            onDisable();
        }
    }

    public void toggle() { setEnabled(!enabled); }

    protected void onEnable() {}

    protected void onDisable() {}
}
