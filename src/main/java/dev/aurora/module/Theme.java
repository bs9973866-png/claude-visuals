package dev.aurora.module;

import java.util.List;

public final class Theme {
    private Theme() {}

    public static final Setting ACCENT = Setting.color("auroraColor1", "Основной цвет", 0x3DF0B0);
    public static final Setting ACCENT2 = Setting.color("auroraColor2", "Второй цвет", 0x8C6BFF);
    public static final Setting GLASS = Setting.mode("glass", "Стекло", 0, "Жидкое", "Простое");
    public static final Setting OPACITY = Setting.slider("glassTint", "Затемнение стекла, %", 40, 0, 90, 5);
    public static final Setting ROUNDING = Setting.slider("glassRadius", "Скругление", 16, 0, 28, 2);
    public static final Setting SCALE = Setting.slider("scale", "Размер, %", 100, 70, 150, 5);
    public static final Setting SPEED = Setting.slider("animSpeed", "Скорость анимаций", 12, 4, 24, 1);

    public static final List<Setting> SETTINGS =
            List.of(ACCENT, ACCENT2, GLASS, OPACITY, ROUNDING, SCALE, SPEED);

    public static final int BG = 0xFF12121F;
    public static final int CARD = 0x22FFFFFF;
    public static final int CARD_HOVER = 0x40FFFFFF;
    public static final int TEXT = 0xFFFFFFFF;
    public static final int MUTED = 0xFFB9B7CC;

    /** Glass tint: dark enough for white text, set by the user. */
    public static int tint() {
        return (Math.round(OPACITY.value * 2.55f) << 24) | 0x0E1426;
    }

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
