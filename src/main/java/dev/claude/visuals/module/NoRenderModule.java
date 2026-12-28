package dev.claude.visuals.module;

public final class NoRenderModule extends Module {
    public final Setting fire = add(Setting.toggle("fire", "Огонь на экране", true));
    public final Setting hurtCam = add(Setting.toggle("hurtCam", "Тряска от урона", true));
    public final Setting overlays = add(Setting.toggle("overlays", "Тыква и иней", true));
    public final Setting nausea = add(Setting.toggle("nausea", "Тошнота и портал", true));
    public final Setting vignette = add(Setting.toggle("vignette", "Виньетка", true));
    public final Setting bossBar = add(Setting.toggle("bossBar", "Полоса босса", false));
    public final Setting fog = add(Setting.toggle("fog", "Туман", true));

    NoRenderModule() {
        super("norender", "No Render", "Убирает лишнее с экрана", Category.VISUALS, false);
    }

    public boolean hides(Setting s) {
        return enabled && s.on();
    }
}
