package dev.aurora.module;

/** Song lines appearing in the world in time with the music. */
public final class LyricsModule extends Module {
    public final Setting mode = add(Setting.mode("mode", "Где показывать", 0, "В мире", "Перед глазами",
            "Только островок"));
    public final Setting size = add(Setting.slider("size", "Размер, %", 100, 50, 200, 10));
    public final Setting volume = add(Setting.slider("volume", "Громкость, %", 70, 0, 100, 5));
    public final Setting offset = add(Setting.slider("offset", "Сдвиг текста, сек", 0, -5, 5, 0.1f));

    public LyricsModule() {
        super("worldlyrics", "World Lyrics", "Текст песни в мире: K старт/стоп", Category.WORLD, true);
    }
}
