package com.claudeclient.modules;

import com.google.gson.Gson;
import java.io.File;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.Minecraft;

public final class WaypointStore {
    public static class Point {
        public String name, world;
        public int x, y, z, dimension;
    }

    private static final Charset UTF8 = Charset.forName("UTF-8");
    private static List<Point> points;

    private static File file() {
        return new File(Minecraft.getMinecraft().mcDataDir, "config/claudeclient-waypoints.json");
    }

    public static List<Point> all() {
        if (points != null) return points;
        points = new ArrayList<Point>();
        if (file().isFile()) {
            try {
                Point[] loaded = new Gson().fromJson(new String(Files.readAllBytes(file().toPath()), UTF8), Point[].class);
                if (loaded != null) points.addAll(Arrays.asList(loaded));
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return points;
    }

    public static String worldKey() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.isSingleplayer()) return "sp:" + mc.getIntegratedServer().getFolderName();
        return mc.getCurrentServerData() == null ? "unknown" : mc.getCurrentServerData().serverIP;
    }

    public static List<Point> current() {
        List<Point> result = new ArrayList<Point>();
        String key = worldKey();
        int dim = Minecraft.getMinecraft().thePlayer.dimension;
        for (Point p : all()) if (key.equals(p.world) && dim == p.dimension) result.add(p);
        return result;
    }

    public static void save() {
        try {
            file().getParentFile().mkdirs();
            Files.write(file().toPath(), new Gson().toJson(all()).getBytes(UTF8));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private WaypointStore() {}
}
