package dev.claude.visuals.module;

public final class TargetEspModule extends Module {
    public final Setting mode = add(Setting.mode("mode", "Стиль", 0, "Кольцо", "Духи", "Маркер"));
    public final Setting speed = add(Setting.slider("speed", "Скорость, %", 100, 30, 300, 10));

    TargetEspModule() {
        super("targetesp", "Target ESP", "Подсветка цели", Category.WORLD, false);
    }
}
