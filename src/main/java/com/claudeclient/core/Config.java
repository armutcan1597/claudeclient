package com.claudeclient.core;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.File;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import net.minecraft.client.Minecraft;

public final class Config {
    private static final Charset UTF8 = Charset.forName("UTF-8");

    private static File file() {
        return new File(Minecraft.getMinecraft().mcDataDir, "config/claudeclient.json");
    }

    public static synchronized void save() {
        JsonObject root = new JsonObject();
        for (Module m : ModuleManager.MODULES) {
            JsonObject o = new JsonObject();
            o.addProperty("enabled", m.isEnabled());
            o.addProperty("key", m.key);
            if (m instanceof HudModule) {
                o.addProperty("x", ((HudModule) m).x);
                o.addProperty("y", ((HudModule) m).y);
            }
            for (Setting s : m.settings) {
                if (s.type == Setting.Type.BOOL) o.addProperty("s:" + s.name, s.bool);
                else if (s.type == Setting.Type.NUMBER) o.addProperty("s:" + s.name, s.number);
                else o.addProperty("s:" + s.name, s.modeName());
            }
            root.add(m.name, o);
        }
        try {
            file().getParentFile().mkdirs();
            Files.write(file().toPath(), new GsonBuilder().setPrettyPrinting().create().toJson(root).getBytes(UTF8));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void load() {
        if (!file().isFile()) return;
        try {
            String json = new String(Files.readAllBytes(file().toPath()), UTF8);
            JsonObject root = new JsonParser().parse(json).getAsJsonObject();
            for (Module m : ModuleManager.MODULES) {
                if (!root.has(m.name)) continue;
                JsonObject o = root.getAsJsonObject(m.name);
                if (o.has("key")) m.key = o.get("key").getAsInt();
                if (m instanceof HudModule && o.has("x") && o.has("y")) {
                    ((HudModule) m).x = o.get("x").getAsInt();
                    ((HudModule) m).y = o.get("y").getAsInt();
                }
                for (Setting s : m.settings) {
                    String k = "s:" + s.name;
                    if (!o.has(k)) continue;
                    if (s.type == Setting.Type.BOOL) s.bool = o.get(k).getAsBoolean();
                    else if (s.type == Setting.Type.NUMBER) s.setNumber(o.get(k).getAsDouble());
                    else s.setMode(Math.max(0, java.util.Arrays.asList(s.modes).indexOf(o.get(k).getAsString())));
                }
                if (o.has("enabled")) m.setEnabled(o.get("enabled").getAsBoolean());
            }
        } catch (Exception e) {
            e.printStackTrace(); // a broken config must not stop the game
        }
    }

    private Config() {}
}
