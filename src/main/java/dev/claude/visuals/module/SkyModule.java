package dev.claude.visuals.module;

/** Custom sky and fog colours with an aurora. Overworld only. */
public final class SkyModule extends Module {
    private static final String[] NAMES = {"Сияние", "Закат", "Claude", "Космос", "Зима"};
    // sky, fog, aurora A, aurora B
    private static final int[][] PALETTES = {
            {0x0B1030, 0x1C2A4A, 0x3DF5A6, 0x7A6BFF},
            {0x5B3A86, 0xF29A77, 0xFF7AA8, 0xFFC36B},
            {0x8A4B38, 0xE8B08A, 0xD97757, 0xFFD9A0},
            {0x05030F, 0x150E2E, 0x9B5CFF, 0x35C8FF},
            {0x8FB4D9, 0xD5E4F2, 0x9FE8FF, 0xC9C4FF},
    };

    public final Setting preset = add(Setting.mode("preset", "Тема", 0, NAMES));
    public final Setting strength = add(Setting.slider("strength", "Насыщенность, %", 100, 10, 100, 5));
    public final Setting aurora = add(Setting.toggle("aurora", "Северное сияние", true));
    public final Setting stars = add(Setting.toggle("stars", "Звёзды", true));

    SkyModule() {
        super("sky", "Custom Sky", "Небо, туман и сияние", Category.WORLD, false);
    }

    private int[] palette() {
        return PALETTES[(int) preset.value];
    }

    public int sky() {
        return palette()[0];
    }

    public int fog() {
        return palette()[1];
    }

    public int auroraColor(boolean second) {
        return palette()[second ? 3 : 2];
    }
}
