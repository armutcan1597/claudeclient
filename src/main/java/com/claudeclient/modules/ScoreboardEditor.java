package com.claudeclient.modules;

import com.claudeclient.core.HudModule;
import com.claudeclient.core.Setting;
import com.claudeclient.core.Theme;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * Replaces the vanilla sidebar without mixins: the display slots are emptied
 * only while the frame is drawn and restored at the end of the same frame.
 */
public class ScoreboardEditor extends HudModule {
    private static final int SLOTS = 19;
    private final Setting hide = add(Setting.bool("Tamamen gizle", false));
    private final Setting pinRight = add(Setting.bool("Saga sabitle", true));
    private final Setting numbers = add(Setting.bool("Sayilari goster", false));
    private final Setting title = add(Setting.bool("Basligi goster", true));
    private final Setting scale = add(Setting.number("Boyut", 1.0, 0.5, 2.0, 0.1));
    private final Setting opacity = add(Setting.number("Arka plan koyulugu", 0.5, 0.0, 1.0, 0.05));

    private Scoreboard hidden;
    private ScoreObjective shown;
    private final ScoreObjective[] saved = new ScoreObjective[SLOTS];

    public ScoreboardEditor() {
        super("Scoreboard Editor", "Skor tablosu. Surukleyecegin zaman 'Saga sabitle'yi kapat.", 300, 70);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void beforeOverlay(RenderGameOverlayEvent.Pre event) {
        if (event.type != RenderGameOverlayEvent.ElementType.ALL || mc.theWorld == null || mc.thePlayer == null) return;
        restore();
        hidden = mc.theWorld.getScoreboard();
        ScoreObjective colored = null;
        ScorePlayerTeam team = hidden.getPlayersTeam(mc.thePlayer.getName());
        if (team != null) {
            int color = team.getChatFormat().getColorIndex();
            if (color >= 0) colored = hidden.getObjectiveInDisplaySlot(3 + color);
        }
        shown = colored != null ? colored : hidden.getObjectiveInDisplaySlot(1);
        // slot 1 is the sidebar, 3..18 are the team coloured sidebars
        for (int i = 1; i < SLOTS; i++) {
            if (i == 2) continue;
            saved[i] = hidden.getObjectiveInDisplaySlot(i);
            if (saved[i] != null) hidden.setObjectiveInDisplaySlot(i, null);
        }
    }

    @SubscribeEvent
    public void endFrame(TickEvent.RenderTickEvent event) {
        if (event.phase == TickEvent.Phase.END) restore();
    }

    private void restore() {
        if (hidden == null) return;
        for (int i = 1; i < SLOTS; i++) {
            if (saved[i] != null) hidden.setObjectiveInDisplaySlot(i, saved[i]);
            saved[i] = null;
        }
        hidden = null;
        shown = null;
    }

    @Override protected void onDisable() { restore(); }

    @Override
    public void render(boolean editing) {
        if (hide.bool && !editing) return;
        String header = "Scoreboard";
        List<String> names = new ArrayList<String>();
        List<String> points = new ArrayList<String>();
        if (shown != null && hidden != null) {
            header = shown.getDisplayName();
            List<Score> scores = new ArrayList<Score>();
            for (Score s : hidden.getSortedScores(shown)) {
                if (s.getPlayerName() != null && !s.getPlayerName().startsWith("#")) scores.add(s);
            }
            // the list is ascending: keep the top 15 and draw the highest first
            for (int i = scores.size() - 1; i >= Math.max(0, scores.size() - 15); i--) {
                Score s = scores.get(i);
                names.add(ScorePlayerTeam.formatPlayerName(hidden.getPlayersTeam(s.getPlayerName()), s.getPlayerName()));
                points.add("§c" + s.getScorePoints());
            }
        } else if (editing) {
            names.add("Ornek satir");
            points.add("§c1");
        } else {
            return;
        }

        int w = title.bool ? mc.fontRendererObj.getStringWidth(header) : 40;
        for (int i = 0; i < names.size(); i++) {
            int row = mc.fontRendererObj.getStringWidth(names.get(i));
            if (numbers.bool) row += 6 + mc.fontRendererObj.getStringWidth(points.get(i));
            w = Math.max(w, row);
        }
        w += 6;
        int head = title.bool ? 11 : 0;
        int h = head + names.size() * 9 + 2;
        float factor = (float) scale.number;
        width = Math.round(w * factor);
        height = Math.round(h * factor);
        if (pinRight.bool) {
            ScaledResolution res = new ScaledResolution(mc);
            x = res.getScaledWidth() - width - 1;
            y = (res.getScaledHeight() - height) / 2;
        }

        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, 0);
        GlStateManager.scale(factor, factor, 1);
        if (background.bool) {
            int alpha = (int) (opacity.number * 255) << 24;
            Gui.drawRect(0, 0, w, h, alpha | 0x141413);
            if (title.bool) Gui.drawRect(0, head - 1, w, head, Theme.ACCENT);
        }
        if (title.bool) {
            mc.fontRendererObj.drawStringWithShadow(header, (w - mc.fontRendererObj.getStringWidth(header)) / 2, 1, color());
        }
        for (int i = 0; i < names.size(); i++) {
            int ry = head + 1 + i * 9;
            mc.fontRendererObj.drawStringWithShadow(names.get(i), 3, ry, color());
            if (numbers.bool) {
                mc.fontRendererObj.drawStringWithShadow(points.get(i), w - 3 - mc.fontRendererObj.getStringWidth(points.get(i)), ry, color());
            }
        }
        GlStateManager.popMatrix();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
    }
}
