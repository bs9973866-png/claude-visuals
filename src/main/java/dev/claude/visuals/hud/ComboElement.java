package dev.claude.visuals.hud;

import dev.claude.visuals.pvp.Combat;
import java.util.Locale;

public final class ComboElement extends TextPanel {
    public ComboElement() {
        super("combo", "Combo & Reach", "Серия и дистанция удара", false, 0.64f, 0.56f);
    }

    @Override
    String[][] parts() {
        boolean recent = System.currentTimeMillis() - Combat.lastAttack < 4000;
        return new String[][] {{"Combo", String.valueOf(Combat.combo)},
                {"Reach", recent ? String.format(Locale.ROOT, "%.2f", Combat.reach) : "-"}};
    }
}
