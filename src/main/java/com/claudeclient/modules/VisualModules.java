package com.claudeclient.modules;

import com.claudeclient.core.Module;
import com.claudeclient.core.Setting;
import com.claudeclient.core.Theme;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MovingObjectPosition;
import net.minecraftforge.client.event.DrawBlockHighlightEvent;
import net.minecraftforge.client.event.FOVUpdateEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

public final class VisualModules {
    public static void register(List<Module> list) {
        list.add(new Zoom());
        list.add(new Fullbright());
        list.add(new TimeChanger());
        list.add(new ClearWeather());
        list.add(new BlockOverlay());
        list.add(new Crosshair());
        list.add(new StaticFov());
        list.add(new HideBossBar());
        list.add(new SkinChanger.Skin());
        list.add(new SkinChanger.Cape());
    }

    /** Hold the zoom key. */
    public static class Zoom extends Module {
        private final Setting factor = add(Setting.number("Yakinlik", 4, 2, 8, 0.5));
        private final Setting smooth = add(Setting.bool("Yumusak kamera", true));
        private final Setting zoomKey = add(Setting.mode("Basili tut", "C", "V", "Z"));
        private boolean zooming, oldSmooth;
        private float oldFov, oldSensitivity;

        public Zoom() { super("Zoom", "Gorsel", "Secili tusu basili tutunca yakinlastirir."); }

        @SubscribeEvent
        public void onTick(TickEvent.RenderTickEvent event) {
            if (event.phase != TickEvent.Phase.START) return;
            int code = Keyboard.getKeyIndex(zoomKey.modeName());
            boolean want = mc.currentScreen == null && Keyboard.isKeyDown(code);
            if (want && !zooming) {
                zooming = true;
                oldFov = mc.gameSettings.fovSetting;
                oldSensitivity = mc.gameSettings.mouseSensitivity;
                oldSmooth = mc.gameSettings.smoothCamera;
                mc.gameSettings.fovSetting = (float) (oldFov / factor.number);
                mc.gameSettings.mouseSensitivity = oldSensitivity * 0.5F;
                if (smooth.bool) mc.gameSettings.smoothCamera = true;
            } else if (!want && zooming) {
                restore();
            }
        }

        private void restore() {
            if (!zooming) return;
            zooming = false;
            mc.gameSettings.fovSetting = oldFov;
            mc.gameSettings.mouseSensitivity = oldSensitivity;
            mc.gameSettings.smoothCamera = oldSmooth;
        }

        @Override protected void onDisable() { restore(); }
    }

    public static class Fullbright extends Module {
        private float oldGamma = 1.0F;
        public Fullbright() { super("Fullbright", "Gorsel", "Parlakligi yukseltir. Bazi sunucular yasaklayabilir."); }
        @Override protected void onEnable() {
            float g = mc.gameSettings.gammaSetting;
            oldGamma = g > 1.0F ? 1.0F : g;
        }
        @SubscribeEvent
        public void onTick(TickEvent.ClientTickEvent event) { mc.gameSettings.gammaSetting = 100.0F; }
        @Override protected void onDisable() { mc.gameSettings.gammaSetting = oldGamma; }
    }

    public static class TimeChanger extends Module {
        private final Setting time = add(Setting.number("Saat (tick)", 6000, 0, 23000, 500));
        public TimeChanger() { super("Time Changer", "Gorsel", "Gorunen gun saatini degistirir (cok oyunculuda yalnizca sende)."); }
        @SubscribeEvent
        public void onTick(TickEvent.RenderTickEvent event) {
            if (event.phase == TickEvent.Phase.START && mc.theWorld != null && !mc.isSingleplayer()) {
                mc.theWorld.setWorldTime((long) time.number);
            }
        }
    }

    public static class ClearWeather extends Module {
        public ClearWeather() { super("Clear Weather", "Gorsel", "Yagmur ve firtina goruntusunu kapatir."); }
        @SubscribeEvent
        public void onTick(TickEvent.RenderTickEvent event) {
            if (event.phase != TickEvent.Phase.START || mc.theWorld == null) return;
            mc.theWorld.setRainStrength(0.0F);
            mc.theWorld.setThunderStrength(0.0F);
        }
    }

    public static class BlockOverlay extends Module {
        private final Setting lineWidth = add(Setting.number("Kalinlik", 2, 1, 6, 0.5));
        public BlockOverlay() { super("Block Overlay", "Gorsel", "Baktigin blogun turuncu cercevesi."); }
        @SubscribeEvent
        public void onHighlight(DrawBlockHighlightEvent event) {
            if (event.target == null || event.target.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK) return;
            BlockPos pos = event.target.getBlockPos();
            Block block = mc.theWorld.getBlockState(pos).getBlock();
            block.setBlockBoundsBasedOnState(mc.theWorld, pos);
            double px = event.player.lastTickPosX + (event.player.posX - event.player.lastTickPosX) * event.partialTicks;
            double py = event.player.lastTickPosY + (event.player.posY - event.player.lastTickPosY) * event.partialTicks;
            double pz = event.player.lastTickPosZ + (event.player.posZ - event.player.lastTickPosZ) * event.partialTicks;
            event.setCanceled(true);
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
            GlStateManager.disableTexture2D();
            GlStateManager.depthMask(false);
            GL11.glLineWidth((float) lineWidth.number);
            GlStateManager.color(0.85F, 0.47F, 0.34F, 1.0F);
            RenderGlobal.drawSelectionBoundingBox(block.getSelectedBoundingBox(mc.theWorld, pos)
                    .expand(0.002, 0.002, 0.002).offset(-px, -py, -pz));
            GL11.glLineWidth(1.0F);
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.depthMask(true);
            GlStateManager.enableTexture2D();
            GlStateManager.disableBlend();
        }
    }

    public static class Crosshair extends Module {
        private final Setting shape = add(Setting.mode("Sekil", "Arti", "Nokta", "Kare"));
        private final Setting size = add(Setting.number("Boyut", 4, 1, 10, 1));
        private final Setting gap = add(Setting.number("Bosluk", 2, 0, 6, 1));
        public Crosshair() { super("Crosshair", "Gorsel", "Ozel nisangah."); }
        @SubscribeEvent
        public void onCrosshair(RenderGameOverlayEvent.Pre event) {
            if (event.type != RenderGameOverlayEvent.ElementType.CROSSHAIRS) return;
            event.setCanceled(true);
            if (mc.gameSettings.thirdPersonView != 0) return;
            int cx = event.resolution.getScaledWidth() / 2;
            int cy = event.resolution.getScaledHeight() / 2;
            int s = (int) size.number, g = (int) gap.number, c = Theme.ACCENT;
            if (shape.mode == 0) {
                Gui.drawRect(cx - g - s, cy, cx - g, cy + 1, c);
                Gui.drawRect(cx + g + 1, cy, cx + g + s + 1, cy + 1, c);
                Gui.drawRect(cx, cy - g - s, cx + 1, cy - g, c);
                Gui.drawRect(cx, cy + g + 1, cx + 1, cy + g + s + 1, c);
            } else if (shape.mode == 1) {
                Gui.drawRect(cx - 1, cy - 1, cx + 1, cy + 1, c);
            } else {
                Gui.drawRect(cx - s, cy - s, cx + s + 1, cy - s + 1, c);
                Gui.drawRect(cx - s, cy + s, cx + s + 1, cy + s + 1, c);
                Gui.drawRect(cx - s, cy - s + 1, cx - s + 1, cy + s, c);
                Gui.drawRect(cx + s, cy - s + 1, cx + s + 1, cy + s, c);
            }
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        }
    }

    public static class StaticFov extends Module {
        public StaticFov() { super("Static FOV", "Gorsel", "Kosma ve iksirlerin FOV degisimini kapatir."); }
        @SubscribeEvent
        public void onFov(FOVUpdateEvent event) { event.newfov = 1.0F; }
    }

    public static class HideBossBar extends Module {
        public HideBossBar() { super("Hide Boss Bar", "Gorsel", "Ustteki boss cubugunu gizler."); }
        @SubscribeEvent
        public void onBossBar(RenderGameOverlayEvent.Pre event) {
            if (event.type == RenderGameOverlayEvent.ElementType.BOSSHEALTH) event.setCanceled(true);
        }
    }

    private VisualModules() {}
}
