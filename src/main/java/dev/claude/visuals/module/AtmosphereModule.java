package dev.claude.visuals.module;

public final class AtmosphereModule extends Module {
    public final Setting weather = add(Setting.mode("weather", "Погода", 0, "Снег", "Дождь"));
    public final Setting amount = add(Setting.slider("amount", "Густота", 700, 100, 1500, 50));
    public final Setting size = add(Setting.slider("size", "Размер, %", 100, 50, 200, 10));
    public final Setting fall = add(Setting.slider("fall", "Скорость, %", 100, 30, 300, 10));
    public final Setting wind = add(Setting.slider("wind", "Ветер, %", 40, 0, 200, 10));
    public final Setting drifts = add(Setting.toggle("drifts", "Сугробы", true));
    public final Setting depth = add(Setting.slider("depth", "Высота сугробов, %", 100, 30, 200, 10));
    public final Setting range = add(Setting.slider("range", "Дальность, чанки", 10, 2, 16, 1));
    public final Setting frost = add(Setting.toggle("frost", "Дымка на экране", true));
    public final Setting hideVanilla = add(Setting.toggle("hideVanilla", "Убрать ванильный дождь", true));

    AtmosphereModule() {
        super("atmosphere", "Atmosphere", "Свой снег, сугробы, дождь", Category.WORLD, false);
    }
}
