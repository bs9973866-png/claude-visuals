package dev.claude.visuals.module;

public final class BlockOutlineModule extends Module {
    public final Setting width = add(Setting.slider("width", "Толщина", 2, 1, 6, 0.5f));
    public final Setting fill = add(Setting.slider("fill", "Заливка, %", 15, 0, 60, 5));
    public final Setting glide = add(Setting.toggle("glide", "Плавный переход", true));
    public final Setting pulse = add(Setting.toggle("pulse", "Пульсация", true));

    BlockOutlineModule() {
        super("blockoutline", "Block Outline", "Своя обводка блока", Category.WORLD, false);
    }
}
