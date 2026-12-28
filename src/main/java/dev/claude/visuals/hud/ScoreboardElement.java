package dev.claude.visuals.hud;

import dev.claude.visuals.module.HudElement;
import dev.claude.visuals.module.Theme;
import dev.claude.visuals.render.Gfx;
import dev.claude.visuals.screen.HudEditorScreen;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardDisplaySlot;
import net.minecraft.scoreboard.ScoreboardEntry;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.Team;
import net.minecraft.text.Text;

public final class ScoreboardElement extends HudElement {
    private record Line(Text name, String score) {}

    private Text title = Text.literal("Scoreboard");
    private List<Line> lines = List.of();

    public ScoreboardElement() {
        super("scoreboard", "Scoreboard", "Свой скорборд", false, 0.992f, 0.55f);
    }

    private boolean update() {
        MinecraftClient mc = MinecraftClient.getInstance();
        Scoreboard board = mc.world == null ? null : mc.world.getScoreboard();
        ScoreboardObjective objective =
                board == null ? null : board.getObjectiveForSlot(ScoreboardDisplaySlot.SIDEBAR);
        if (objective == null) {
            title = Text.literal("Scoreboard");
            lines = List.of(new Line(Text.literal("Пример строки"), "1"));
            return mc.currentScreen instanceof HudEditorScreen;
        }
        title = objective.getDisplayName();
        List<ScoreboardEntry> entries = new ArrayList<>(board.getScoreboardEntries(objective));
        entries.removeIf(ScoreboardEntry::hidden);
        entries.sort(Comparator.comparingInt(ScoreboardEntry::value).reversed());
        List<Line> result = new ArrayList<>();
        for (ScoreboardEntry e : entries.subList(0, Math.min(15, entries.size()))) {
            Text name = Team.decorateName(board.getScoreHolderTeam(e.owner()), e.name());
            result.add(new Line(name, String.valueOf(e.value())));
        }
        lines = result;
        return true;
    }

    @Override
    public float width(Gfx g, float k) {
        update();
        float w = Math.max(130 * k, g.textWidth(title, 16 * k, true) + 24 * k);
        for (Line l : lines) {
            w = Math.max(w, g.textWidth(l.name, 14 * k, false) + g.textWidth(l.score, 14 * k, true) + 36 * k);
        }
        return w;
    }

    @Override
    public float height(Gfx g, float k) {
        update();
        return (34 + lines.size() * 18) * k;
    }

    @Override
    public void draw(Gfx g, float x, float y, float k) {
        if (!update()) return;
        float w = width(g, k);
        panel(g, x, y, w, height(g, k), k);
        g.text(title, x + (w - g.textWidth(title, 16 * k, true)) / 2, y + 16 * k, 16 * k, true, Theme.TEXT);
        float rowY = y + 38 * k;
        for (Line l : lines) {
            g.text(l.name, x + 12 * k, rowY, 14 * k, false, Theme.TEXT);
            g.text(l.score, x + w - 12 * k - g.textWidth(l.score, 14 * k, true), rowY, 14 * k, true, Theme.accent());
            rowY += 18 * k;
        }
    }
}
