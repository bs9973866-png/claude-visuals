package dev.aurora.module;

public enum Category {
    HUD("HUD"),
    COMBAT("PvP"),
    UTIL("Утилиты"),
    VISUALS("Визуалы"),
    WORLD("Мир"),
    MISC("Прочее");

    public final String title;

    Category(String title) {
        this.title = title;
    }
}
