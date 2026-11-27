package com.claudeclient.modules;

import com.claudeclient.core.Module;
import com.claudeclient.core.Setting;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.imageio.ImageIO;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.client.renderer.ImageBufferDownload;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Local only: other players keep seeing your real skin and cape. */
public abstract class SkinChanger extends Module {
    private static final String NONE = "Kapali";

    protected final Setting file;
    private final String folder;
    private final PlayerTextures.Slot slot;

    private PlayerTextures.Handle texture, model;
    private NetworkPlayerInfo applied;
    private Object originalTexture, originalModel;
    private ResourceLocation location;
    private String loadedName, appliedModel;
    protected String wantedModel;
    private boolean failed;

    private SkinChanger(String name, String description, String folder, PlayerTextures.Slot slot) {
        super(name, "Gorsel", description);
        this.folder = folder;
        this.slot = slot;
        this.file = add(Setting.mode("Dosya", NONE));
    }

    protected File directory() {
        return new File(mc.mcDataDir, "claudeclient/" + folder);
    }

    /** Re-reads the folder and keeps the current choice by name. */
    public void scan() {
        directory().mkdirs();
        List<String> names = new ArrayList<String>();
        names.add(NONE);
        String[] found = directory().list();
        if (found != null) {
            Arrays.sort(found);
            for (String n : found) if (n.toLowerCase(java.util.Locale.ROOT).endsWith(".png")) names.add(n);
        }
        String current = file.modeName();
        file.modes = names.toArray(new String[names.size()]);
        file.setMode(Math.max(0, names.indexOf(current)));
    }

    @Override protected void onEnable() {
        scan();
        failed = false;
        loadedName = null;
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || mc.thePlayer == null || mc.getNetHandler() == null) return;
        String selected = file.modeName();
        if (!selected.equals(loadedName)) {
            revert();
            release();
            loadedName = selected;
            failed = false;
            if (!selected.equals(NONE)) load(selected);
        }
        if (location == null || failed) return;
        NetworkPlayerInfo info = mc.getNetHandler().getPlayerInfo(mc.thePlayer.getUniqueID());
        if (info == null) return;
        try {
            if (texture == null) {
                texture = PlayerTextures.find(info, slot);
                if (slot == PlayerTextures.Slot.SKIN) model = PlayerTextures.find(info, PlayerTextures.Slot.MODEL);
                if (texture == null) {
                    fail("Doku alani bulunamadi.");
                    return;
                }
            }
            if (applied != info) {
                revert();
                applied = info;
                originalTexture = texture.get(info);
                if (model != null) originalModel = model.get(info);
            }
            // Minecraft loads real textures in the background, so re-apply when they arrive
            Object now = texture.get(info);
            if (now != location) {
                originalTexture = now;
                texture.set(info, location);
            }
            if (model != null) {
                Object type = model.get(info);
                if (type != wantedModel) {
                    if (type != appliedModel) originalModel = type;
                    model.set(info, wantedModel);
                    appliedModel = wantedModel;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            fail("Uygulanamadi, log dosyasina bak.");
        }
    }

    private void load(String name) {
        InputStream in = null;
        try {
            in = Files.newInputStream(new File(directory(), name).toPath());
            BufferedImage image = ImageIO.read(in);
            if (image == null) throw new IOException("not a png");
            image = prepare(image);
            if (image == null) {
                fail(name + ": boyut uygun degil.");
                return;
            }
            location = mc.getTextureManager().getDynamicTextureLocation("claude_" + folder, new DynamicTexture(image));
            wantedModel = chooseModel();
        } catch (IOException e) {
            e.printStackTrace();
            fail(name + " okunamadi.");
        } finally {
            if (in != null) {
                try { in.close(); } catch (IOException ignored) { }
            }
        }
    }

    /** Validates the image; returns null when the size is not supported. */
    protected abstract BufferedImage prepare(BufferedImage image);

    protected String chooseModel() { return null; }

    private void fail(String message) {
        failed = true;
        if (mc.thePlayer != null) {
            mc.thePlayer.addChatMessage(new ChatComponentText("§6[Claude] §f" + name + ": " + message));
        }
    }

    private void revert() {
        if (applied == null) return;
        try {
            if (texture != null) texture.set(applied, originalTexture);
            if (model != null) model.set(applied, originalModel);
        } catch (Exception e) {
            e.printStackTrace();
        }
        applied = null;
        appliedModel = null;
    }

    private void release() {
        if (location != null) mc.getTextureManager().deleteTexture(location);
        location = null;
    }

    @Override protected void onDisable() {
        revert();
        release();
        loadedName = null;
    }

    public static class Skin extends SkinChanger {
        private final Setting arms = add(Setting.mode("Kol modeli", "Klasik", "Ince"));
        private int lastArms;

        public Skin() {
            super("Skin Changer", "Sadece sende gorunur. PNG: .minecraft/claudeclient/skins (listeyi yenilemek icin kapat-ac).",
                    "skins", PlayerTextures.Slot.SKIN);
            scan();
        }

        @SubscribeEvent
        public void onArms(TickEvent.ClientTickEvent event) {
            if (arms.mode != lastArms) {
                lastArms = arms.mode;
                wantedModel = chooseModel();
            }
        }

        @Override protected String chooseModel() { return arms.mode == 1 ? "slim" : "default"; }

        @Override protected BufferedImage prepare(BufferedImage image) {
            if (image.getWidth() != 64 || (image.getHeight() != 64 && image.getHeight() != 32)) return null;
            return new ImageBufferDownload().parseUserSkin(image);
        }
    }

    public static class Cape extends SkinChanger {
        public Cape() {
            super("Cape Changer", "Sadece sende gorunur. PNG: .minecraft/claudeclient/capes (listeyi yenilemek icin kapat-ac).",
                    "capes", PlayerTextures.Slot.CAPE);
            installDefault();
            scan();
        }

        private void installDefault() {
            File target = new File(directory(), "claude.png");
            if (target.exists()) return;
            directory().mkdirs();
            InputStream in = SkinChanger.class.getResourceAsStream("/assets/claudeclient/cape.png");
            if (in == null) return;
            try {
                try {
                    Files.copy(in, target.toPath());
                } finally {
                    in.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        @Override protected BufferedImage prepare(BufferedImage image) {
            int w = image.getWidth(), h = image.getHeight();
            return w >= 64 && w <= 1024 && w % 64 == 0 && h * 2 == w ? image : null;
        }
    }
}
