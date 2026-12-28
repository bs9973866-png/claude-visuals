package dev.claude.visuals.hud;

import dev.claude.visuals.pvp.Tps;
import java.util.Locale;

public final class TpsElement extends TextPanel {
    public TpsElement() {
        super("tps", "TPS", "Лагает ли сервер", false, 0.008f, 0.12f);
    }

    @Override
    String[][] parts() {
        return new String[][] {{"TPS", String.format(Locale.ROOT, "%.1f", Tps.tps)}};
    }
}
