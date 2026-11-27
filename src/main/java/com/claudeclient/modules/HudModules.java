package com.claudeclient.modules;

import com.claudeclient.core.HudModule;
import com.claudeclient.core.Module;
import com.claudeclient.core.Setting;
import com.claudeclient.core.Theme;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public final class HudModules {
    public static void register(List<Module> list) {
        list.add(new Watermark());
        list.add(new Fps());
        list.add(new Cps());
        list.add(new Keystrokes());
        list.add(new Coordinates());
        list.add(new Direction());
        list.add(new Armor());
        list.add(new Potions());
        list.add(new Ping());
        list.add(new Clock());
        list.add(new Memory());
        list.add(new ServerAddress());
        list.add(new Speed());
        list.add(new Combo());
        list.add(new Reach());
        list.add(new ItemCounter());
        list.add(new SessionTime());
        list.add(new DayCounter());
        list.add(new Biome());
        list.add(new Saturation());
        list.add(new PackDisplay());
        list.add(new Waypoints());
        list.add(new ScoreboardEditor());
    }

    public static class Watermark extends HudModule {
        public Watermark() { super("Watermark", "Client adini gosterir.", 4, 4); accentText.bool = true; }
        @Override public void render(boolean editing) { lines("Claude Client"); }
    }

    public static class Fps extends HudModule {
        public Fps() { super("FPS", "Saniyedeki kare sayisi.", 4, 20); }
        @Override public void render(boolean editing) { lines(Minecraft.getDebugFPS() + " FPS"); }
    }

    public static class Cps extends HudModule {
        private final LinkedList<Long> leftClicks = new LinkedList<Long>();
        private final LinkedList<Long> rightClicks = new LinkedList<Long>();
        public Cps() { super("CPS", "Saniyedeki tiklama sayisi.", 4, 36); }
        @SubscribeEvent
        public void onMouse(MouseEvent event) {
            if (!event.buttonstate) return;
            if (event.button == 0) leftClicks.add(System.currentTimeMillis());
            if (event.button == 1) rightClicks.add(System.currentTimeMillis());
        }
        private static int count(LinkedList<Long> clicks) {
            long limit = System.currentTimeMillis() - 1000;
            while (!clicks.isEmpty() && clicks.getFirst() < limit) clicks.removeFirst();
            return clicks.size();
        }
        @Override public void render(boolean editing) { lines(count(leftClicks) + " | " + count(rightClicks) + " CPS"); }
    }

    public static class Keystrokes extends HudModule {
        public Keystrokes() { super("Keystrokes", "Basilan hareket ve fare tuslari.", 4, 150); }
        private void key(String label, KeyBinding bind, int dx, int dy, int w) {
            boolean down = bind.isKeyDown();
            Gui.drawRect(x + dx, y + dy, x + dx + w, y + dy + 18, down ? Theme.ACCENT : Theme.HUD_BG);
            mc.fontRendererObj.drawStringWithShadow(label, x + dx + (w - mc.fontRendererObj.getStringWidth(label)) / 2, y + dy + 5, color());
        }
        @Override public void render(boolean editing) {
            width = 58;
            height = 78;
            key("W", mc.gameSettings.keyBindForward, 20, 0, 18);
            key("A", mc.gameSettings.keyBindLeft, 0, 20, 18);
            key("S", mc.gameSettings.keyBindBack, 20, 20, 18);
            key("D", mc.gameSettings.keyBindRight, 40, 20, 18);
            key("LMB", mc.gameSettings.keyBindAttack, 0, 40, 28);
            key("RMB", mc.gameSettings.keyBindUseItem, 30, 40, 28);
            key("SPACE", mc.gameSettings.keyBindJump, 0, 60, 58);
        }
    }

    public static class Coordinates extends HudModule {
        public Coordinates() { super("Coordinates", "X, Y, Z konumu.", 4, 52); }
        @Override public void render(boolean editing) {
            lines("X: " + MathHelper.floor_double(mc.thePlayer.posX),
                  "Y: " + MathHelper.floor_double(mc.thePlayer.posY),
                  "Z: " + MathHelper.floor_double(mc.thePlayer.posZ));
        }
    }

    public static class Direction extends HudModule {
        private static final String[] NAMES = {"Guney (+Z)", "Bati (-X)", "Kuzey (-Z)", "Dogu (+X)"};
        public Direction() { super("Direction", "Baktigin yon.", 4, 90); }
        @Override public void render(boolean editing) {
            lines(NAMES[MathHelper.floor_double(mc.thePlayer.rotationYaw * 4.0 / 360.0 + 0.5) & 3]);
        }
    }

    public static class Armor extends HudModule {
        public Armor() { super("Armor Status", "Zirh ve eldeki esyanin dayanikliligi.", 120, 4); }
        @Override public void render(boolean editing) {
            List<ItemStack> items = new ArrayList<ItemStack>();
            for (int i = 3; i >= 0; i--) {
                ItemStack s = mc.thePlayer.getCurrentArmor(i);
                if (s != null) items.add(s);
            }
            if (mc.thePlayer.getHeldItem() != null) items.add(mc.thePlayer.getHeldItem());
            if (items.isEmpty() && editing) items.add(new ItemStack(Items.diamond_chestplate));
            width = 52;
            height = Math.max(18, items.size() * 18);
            int row = 0;
            for (ItemStack s : items) {
                int iy = y + row++ * 18;
                GlStateManager.enableRescaleNormal();
                RenderHelper.enableGUIStandardItemLighting();
                mc.getRenderItem().renderItemAndEffectIntoGUI(s, x, iy);
                mc.getRenderItem().renderItemOverlays(mc.fontRendererObj, s, x, iy);
                RenderHelper.disableStandardItemLighting();
                GlStateManager.disableRescaleNormal();
                if (s.isItemStackDamageable()) {
                    mc.fontRendererObj.drawStringWithShadow(String.valueOf(s.getMaxDamage() - s.getItemDamage()), x + 20, iy + 5, color());
                }
            }
        }
    }

    public static class Potions extends HudModule {
        public Potions() { super("Potion Status", "Aktif iksir etkileri.", 180, 4); }
        @Override public void render(boolean editing) {
            List<String> text = new ArrayList<String>();
            for (PotionEffect e : mc.thePlayer.getActivePotionEffects()) {
                text.add(I18n.format(e.getEffectName()) + " " + (e.getAmplifier() + 1) + "  " + Potion.getDurationString(e));
            }
            if (text.isEmpty() && editing) text.add("Hiz 2  1:30");
            if (!text.isEmpty()) lines(text.toArray(new String[text.size()]));
        }
    }

    public static class Ping extends HudModule {
        public Ping() { super("Ping", "Sunucu gecikmesi.", 4, 106); }
        @Override public void render(boolean editing) {
            NetworkPlayerInfo info = mc.getNetHandler() == null ? null : mc.getNetHandler().getPlayerInfo(mc.thePlayer.getUniqueID());
            lines((info == null ? 0 : info.getResponseTime()) + " ms");
        }
    }

    public static class Clock extends HudModule {
        private final Setting seconds = add(Setting.bool("Saniye", false));
        public Clock() { super("Clock", "Bilgisayar saati.", 4, 122); }
        @Override public void render(boolean editing) {
            lines(new SimpleDateFormat(seconds.bool ? "HH:mm:ss" : "HH:mm").format(new Date()));
        }
    }

    public static class Memory extends HudModule {
        public Memory() { super("Memory", "Java bellek kullanimi.", 80, 20); }
        @Override public void render(boolean editing) {
            Runtime r = Runtime.getRuntime();
            lines("RAM %" + (r.totalMemory() - r.freeMemory()) * 100 / r.maxMemory());
        }
    }

    public static class ServerAddress extends HudModule {
        public ServerAddress() { super("Server Address", "Bagli sunucu adresi.", 80, 36); }
        @Override public void render(boolean editing) {
            lines(mc.isSingleplayer() || mc.getCurrentServerData() == null ? "Tek oyunculu" : mc.getCurrentServerData().serverIP);
        }
    }

    public static class Speed extends HudModule {
        public Speed() { super("Speed Meter", "Yatay hiz (blok/saniye).", 80, 52); }
        @Override public void render(boolean editing) {
            double dx = mc.thePlayer.posX - mc.thePlayer.prevPosX;
            double dz = mc.thePlayer.posZ - mc.thePlayer.prevPosZ;
            lines(String.format("%.2f b/s", Math.sqrt(dx * dx + dz * dz) * 20));
        }
    }

    public static class Combo extends HudModule {
        private Entity target;
        private int combo, lastHurt;
        private long attackedAt, hitAt;
        public Combo() { super("Combo Counter", "Arka arkaya vurus sayisi.", 80, 68); }
        @SubscribeEvent
        public void onAttack(AttackEntityEvent event) {
            if (event.entityPlayer != mc.thePlayer) return;
            if (event.target != target) { combo = 0; lastHurt = 0; }
            target = event.target;
            attackedAt = System.currentTimeMillis();
        }
        @SubscribeEvent
        public void onTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END || mc.thePlayer == null) return;
            long now = System.currentTimeMillis();
            if (target instanceof EntityLivingBase) {
                int hurt = ((EntityLivingBase) target).hurtTime;
                if (hurt > lastHurt && now - attackedAt < 1000) { combo++; hitAt = now; }
                lastHurt = hurt;
            }
            if (mc.thePlayer.hurtTime > 8 || now - hitAt > 3000) combo = 0;
        }
        @Override public void render(boolean editing) { lines(combo + " Combo"); }
    }

    public static class Reach extends HudModule {
        private double distance;
        private long time;
        public Reach() { super("Reach Display", "Son vurusun mesafesi (yalnizca gosterir).", 80, 84); }
        @SubscribeEvent
        public void onAttack(AttackEntityEvent event) {
            if (event.entityPlayer != mc.thePlayer || mc.objectMouseOver == null || mc.objectMouseOver.hitVec == null) return;
            Vec3 eyes = mc.thePlayer.getPositionEyes(1.0F);
            distance = eyes.distanceTo(mc.objectMouseOver.hitVec);
            time = System.currentTimeMillis();
        }
        @Override public void render(boolean editing) {
            lines(System.currentTimeMillis() - time > 3000 ? "- blok" : String.format("%.2f blok", distance));
        }
    }

    public static class ItemCounter extends HudModule {
        public ItemCounter() { super("Item Counter", "Envanterdeki ok ve altin elma sayisi.", 80, 100); }
        @Override public void render(boolean editing) {
            int arrows = 0, apples = 0;
            for (ItemStack s : mc.thePlayer.inventory.mainInventory) {
                if (s == null) continue;
                if (s.getItem() == Items.arrow) arrows += s.stackSize;
                if (s.getItem() == Items.golden_apple) apples += s.stackSize;
            }
            lines("Ok: " + arrows, "Altin elma: " + apples);
        }
    }

    public static class SessionTime extends HudModule {
        private final long start = System.currentTimeMillis();
        public SessionTime() { super("Session Time", "Oyunun acik kalma suresi.", 80, 126); }
        @Override public void render(boolean editing) {
            long s = (System.currentTimeMillis() - start) / 1000;
            lines(String.format("%02d:%02d:%02d", s / 3600, s / 60 % 60, s % 60));
        }
    }

    public static class DayCounter extends HudModule {
        public DayCounter() { super("Day Counter", "Dunyadaki gun sayisi.", 180, 100); }
        @Override public void render(boolean editing) { lines("Gun " + mc.theWorld.getWorldTime() / 24000L); }
    }

    public static class Biome extends HudModule {
        public Biome() { super("Biome", "Bulundugun biyom.", 180, 116); }
        @Override public void render(boolean editing) {
            BlockPos pos = new BlockPos(mc.thePlayer);
            if (mc.theWorld.isBlockLoaded(pos)) lines(mc.theWorld.getBiomeGenForCoords(pos).biomeName);
        }
    }

    public static class Saturation extends HudModule {
        public Saturation() { super("Saturation", "Doygunluk degeri.", 180, 132); }
        @Override public void render(boolean editing) {
            lines(String.format("Doygunluk %.1f", mc.thePlayer.getFoodStats().getSaturationLevel()));
        }
    }

    public static class PackDisplay extends HudModule {
        public PackDisplay() { super("Pack Display", "Aktif kaynak paketi.", 180, 148); }
        @Override public void render(boolean editing) {
            int n = mc.getResourcePackRepository().getRepositoryEntries().size();
            lines(n == 0 ? "Varsayilan paket" : mc.getResourcePackRepository().getRepositoryEntries().get(n - 1).getResourcePackName());
        }
    }

    public static class Waypoints extends HudModule {
        public Waypoints() { super("Waypoints", "Kayitli noktalara uzaklik. /cwp ile yonet.", 180, 164); }
        @Override public void render(boolean editing) {
            List<String> text = new ArrayList<String>();
            for (WaypointStore.Point p : WaypointStore.current()) {
                double dx = p.x - mc.thePlayer.posX, dy = p.y - mc.thePlayer.posY, dz = p.z - mc.thePlayer.posZ;
                text.add(p.name + " (" + p.x + ", " + p.y + ", " + p.z + ") " + (int) Math.sqrt(dx * dx + dy * dy + dz * dz) + "m");
                if (text.size() == 8) break;
            }
            if (text.isEmpty() && editing) text.add("Ev (0, 64, 0) 10m");
            if (!text.isEmpty()) lines(text.toArray(new String[text.size()]));
        }
    }

    private HudModules() {}
}
