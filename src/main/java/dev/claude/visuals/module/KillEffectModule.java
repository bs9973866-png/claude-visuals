package dev.claude.visuals.module;

public final class KillEffectModule extends Module {
    public final Setting mode = add(Setting.mode("mode", "Стиль", 0, "Молния", "Взрыв", "Дух"));

    KillEffectModule() {
        super("killeffect", "Kill Effect", "Эффект при убийстве", Category.WORLD, false);
    }
}
