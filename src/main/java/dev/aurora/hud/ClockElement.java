package dev.aurora.hud;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public final class ClockElement extends TextPanel {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    public ClockElement() {
        super("clock", "Clock", "Реальное время", false, 0.73f, 0.012f);
    }

    @Override
    String[][] parts() {
        return new String[][] {{"Время", LocalTime.now().format(FORMAT)}};
    }
}
