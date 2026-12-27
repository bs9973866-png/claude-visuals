package dev.claude.visuals.module;

public enum Category {
    HUD("HUD"),
    VISUALS("Визуалы"),
    WORLD("Мир"),
    MISC("Прочее");

    public final String title;

    Category(String title) {
        this.title = title;
    }
}
