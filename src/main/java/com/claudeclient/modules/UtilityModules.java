package com.claudeclient.modules;

import com.claudeclient.core.Module;
import com.claudeclient.core.Setting;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;

public final class UtilityModules {
    public static void register(List<Module> list) {
        list.add(new ToggleSprint());
        list.add(new ToggleSneak());
        list.add(new AutoGg());
        list.add(new NickHider());
        list.add(new ChatTimestamps());
    }

    private static boolean physicallyDown(KeyBinding bind) {
        int code = bind.getKeyCode();
        return code > 0 && Keyboard.isKeyDown(code);
    }

    public static class ToggleSprint extends Module {
        public ToggleSprint() { super("Toggle Sprint", "Araclar", "Ileri giderken kosmayi acik tutar."); }
        @SubscribeEvent
        public void onTick(TickEvent.ClientTickEvent event) {
            if (event.phase == TickEvent.Phase.START && mc.thePlayer != null && mc.currentScreen == null) {
                KeyBinding.setKeyBindState(mc.gameSettings.keyBindSprint.getKeyCode(), true);
            }
        }
        @Override protected void onDisable() {
            KeyBinding.setKeyBindState(mc.gameSettings.keyBindSprint.getKeyCode(), physicallyDown(mc.gameSettings.keyBindSprint));
        }
    }

    public static class ToggleSneak extends Module {
        private boolean sneaking, wasDown;
        public ToggleSneak() { super("Toggle Sneak", "Araclar", "Egilme tusuna basinca ac / kapat."); }
        @SubscribeEvent
        public void onTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.START || mc.thePlayer == null || mc.currentScreen != null) return;
            boolean down = physicallyDown(mc.gameSettings.keyBindSneak);
            if (down && !wasDown) sneaking = !sneaking;
            wasDown = down;
            KeyBinding.setKeyBindState(mc.gameSettings.keyBindSneak.getKeyCode(), sneaking);
        }
        @Override protected void onDisable() {
            sneaking = false;
            KeyBinding.setKeyBindState(mc.gameSettings.keyBindSneak.getKeyCode(), false);
        }
    }

    public static class AutoGg extends Module {
        private final Setting message = add(Setting.mode("Mesaj", "gg", "GG", "gg wp"));
        private final Setting delay = add(Setting.number("Gecikme (sn)", 1, 0, 5, 0.5));
        private long sendAt, lastSent;
        public AutoGg() { super("Auto GG", "Araclar", "Hypixel oyun sonu ozetinde gg yazar."); }
        @SubscribeEvent
        public void onChat(ClientChatReceivedEvent event) {
            if (event.type == 2 || mc.isSingleplayer() || mc.getCurrentServerData() == null) return;
            String ip = mc.getCurrentServerData().serverIP.toLowerCase(java.util.Locale.ROOT).split(":")[0];
            if (!ip.equals("hypixel.net") && !ip.endsWith(".hypixel.net")) return;
            String text = event.message.getUnformattedText().replaceAll("§.", "").trim();
            // player messages contain ':' so they cannot trigger this
            if (!text.startsWith("1st Killer") && !text.startsWith("Winner:") && !text.startsWith("Winning Team")) return;
            long now = System.currentTimeMillis();
            if (now - lastSent > 10000 && sendAt == 0) sendAt = now + (long) (delay.number * 1000);
        }
        @SubscribeEvent
        public void onTick(TickEvent.ClientTickEvent event) {
            if (sendAt == 0 || System.currentTimeMillis() < sendAt) return;
            sendAt = 0;
            if (mc.thePlayer != null) {
                lastSent = System.currentTimeMillis();
                mc.thePlayer.sendChatMessage(message.modeName());
            }
        }
        @Override protected void onDisable() { sendAt = 0; }
    }

    /** Only changes what is shown in your own chat. */
    public static class NickHider extends Module {
        public NickHider() { super("Nick Hider", "Araclar", "Sohbette adini 'Sen' yapar (bu mesajlarda renkler sadelesir)."); }
        @SubscribeEvent(priority = EventPriority.LOW)
        public void onChat(ClientChatReceivedEvent event) {
            if (event.type == 2) return;
            String own = mc.getSession().getUsername();
            String text = event.message.getFormattedText();
            if (text.contains(own)) event.message = new ChatComponentText(text.replace(own, "Sen"));
        }
    }

    public static class ChatTimestamps extends Module {
        public ChatTimestamps() { super("Chat Timestamps", "Araclar", "Sohbet mesajlarina saat ekler."); }
        @SubscribeEvent(priority = EventPriority.LOWEST)
        public void onChat(ClientChatReceivedEvent event) {
            if (event.type == 2) return;
            IChatComponent line = new ChatComponentText("§8[" + new SimpleDateFormat("HH:mm").format(new Date()) + "] §r");
            line.appendSibling(event.message);
            event.message = line;
        }
    }

    private UtilityModules() {}
}
