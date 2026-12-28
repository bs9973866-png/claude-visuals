package dev.claude.visuals.module;

public final class TimeChangerModule extends Module {
    private static final long[] TIMES = {1000, 6000, 12500, 18000};
    private final Setting mode = add(Setting.mode("mode", "Время", 2, "Утро", "День", "Закат", "Ночь"));

    TimeChangerModule() {
        super("timechanger", "Time Changer", "Своё время суток", Category.WORLD, false);
    }

    public long time() {
        return TIMES[(int) mode.value];
    }
}
