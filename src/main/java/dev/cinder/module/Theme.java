package dev.cinder.module;

import java.util.List;

public final class Theme {
    private Theme() {}

    public static final Setting ACCENT = Setting.color("color1", "Основной цвет", 0xFF6A2B);
    public static final Setting ACCENT2 = Setting.color("color2", "Второй цвет", 0xFFC247);
    public static final Setting STYLE = Setting.mode("hudStyle", "Стиль HUD", 0, "Угли", "Полоса", "Чистый");
    public static final Setting GLOW = Setting.toggle("glow", "Свечение", true);
    public static final Setting OPACITY = Setting.slider("panel", "Фон HUD, %", 80, 0, 100, 5);
    public static final Setting ROUNDING = Setting.slider("corner", "Скругление", 5, 0, 20, 1);
    public static final Setting SCALE = Setting.slider("scale", "Размер, %", 100, 70, 150, 5);
    public static final Setting SPEED = Setting.slider("animSpeed", "Скорость анимаций", 12, 4, 24, 1);

    public static final List<Setting> SETTINGS =
            List.of(ACCENT, ACCENT2, STYLE, GLOW, OPACITY, ROUNDING, SCALE, SPEED);

    public static final int BG = 0xFF0E0C11;
    public static final int SIDEBAR = 0xFF141118;
    public static final int CARD = 0xFF1D1922;
    public static final int CARD_HOVER = 0xFF2C2633;
    public static final int TEXT = 0xFFF7F1EC;
    public static final int MUTED = 0xFF948B9C;

    public static int accent() {
        return ACCENT.rgb();
    }

    public static int accent2() {
        return ACCENT2.rgb();
    }

    /** A point on the gradient between the two theme colours. */
    public static int gradient(float t) {
        return mix(accent(), accent2(), Math.max(0, Math.min(1, t)));
    }

    /** Text colour that stays readable on top of the given colour. */
    public static int on(int color) {
        int luma = (((color >> 16) & 255) * 3 + ((color >> 8) & 255) * 6 + (color & 255)) / 10;
        return luma > 150 ? BG : TEXT;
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
