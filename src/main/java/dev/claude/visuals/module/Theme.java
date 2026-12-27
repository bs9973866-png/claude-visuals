package dev.claude.visuals.module;

import java.util.List;

public final class Theme {
    private Theme() {}

    public static final int[] ACCENTS = {0xFFD97757, 0xFFE5A55D, 0xFF7FB77E, 0xFF6FA8DC, 0xFFA48BE0, 0xFFE07A9B};

    public static final Setting ACCENT = Setting.color("accent", "Акцент", 0, ACCENTS.length);
    public static final Setting OPACITY = Setting.slider("opacity", "Фон HUD, %", 85, 0, 100, 5);
    public static final Setting ROUNDING = Setting.slider("rounding", "Скругление", 12, 0, 20, 1);
    public static final Setting SCALE = Setting.slider("scale", "Размер, %", 100, 70, 150, 5);
    public static final Setting SPEED = Setting.slider("animSpeed", "Скорость анимаций", 12, 4, 24, 1);

    public static final List<Setting> SETTINGS = List.of(ACCENT, OPACITY, ROUNDING, SCALE, SPEED);

    public static final int BG = 0xFF1A1918;
    public static final int SIDEBAR = 0xFF211F1D;
    public static final int CARD = 0xFF2A2826;
    public static final int CARD_HOVER = 0xFF33302D;
    public static final int TEXT = 0xFFF5F1EA;
    public static final int MUTED = 0xFF9B958C;

    public static int accent() {
        return ACCENTS[(int) ACCENT.value];
    }

    public static float speed() {
        return SPEED.value;
    }

    public static int hudBackground() {
        return (Math.round(OPACITY.value * 2.55f) << 24) | (BG & 0xFFFFFF);
    }

    /** UI scale factor for the given framebuffer height. */
    public static float scale(int screenHeight) {
        float auto = Math.max(0.75f, Math.min(2f, screenHeight / 900f));
        return auto * SCALE.value / 100f;
    }

    public static int mix(int a, int b, float t) {
        int out = 0;
        for (int shift = 0; shift <= 24; shift += 8) {
            int ca = (a >>> shift) & 255, cb = (b >>> shift) & 255;
            out |= Math.round(ca + (cb - ca) * t) << shift;
        }
        return out;
    }
}
