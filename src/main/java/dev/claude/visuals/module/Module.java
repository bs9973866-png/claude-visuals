package dev.claude.visuals.module;

import dev.claude.visuals.render.Anim;
import java.util.ArrayList;
import java.util.List;

public class Module {
    public final String id, name, description;
    public final Category category;
    public final List<Setting> settings = new ArrayList<>();
    public boolean enabled;
    /** GLFW key that toggles the module, 0 = none. */
    public int key;
    /** 0 = hidden, 1 = fully visible. */
    public final Anim visibility = new Anim();

    public Module(String id, String name, String description, Category category, boolean enabled) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.category = category;
        this.enabled = enabled;
    }

    protected Setting add(Setting s) {
        settings.add(s);
        return s;
    }
}
