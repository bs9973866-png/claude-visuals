package dev.claude.visuals.hud;

import java.util.Locale;

public final class SessionElement extends TextPanel {
    private final long start = System.currentTimeMillis();

    public SessionElement() {
        super("session", "Session", "Сколько ты играешь", false, 0.27f, 0.012f);
    }

    @Override
    String[][] parts() {
        long s = (System.currentTimeMillis() - start) / 1000;
        return new String[][] {{"Сессия", String.format(Locale.ROOT, "%d:%02d:%02d", s / 3600, s / 60 % 60, s % 60)}};
    }
}
