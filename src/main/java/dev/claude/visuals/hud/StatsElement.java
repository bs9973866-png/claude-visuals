package dev.claude.visuals.hud;

import dev.claude.visuals.module.Setting;
import dev.claude.visuals.pvp.Combat;
import java.util.Locale;

public final class StatsElement extends TextPanel {
    private final Setting mobs = add(Setting.toggle("mobs", "Считать мобов", false));

    public StatsElement() {
        super("stats", "Battle Stats", "Киллы, смерти, K/D", false, 0.008f, 0.3f);
    }

    public boolean countMobs() {
        return mobs.on();
    }

    @Override
    String[][] parts() {
        float kd = Combat.kills / (float) Math.max(1, Combat.deaths);
        return new String[][] {{"K", String.valueOf(Combat.kills)}, {"D", String.valueOf(Combat.deaths)},
                {"K/D", String.format(Locale.ROOT, "%.1f", kd)},
                {"Серия", Combat.streak + " / " + Combat.bestStreak}};
    }
}
