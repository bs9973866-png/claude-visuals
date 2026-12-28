package dev.claude.visuals.screen;

import dev.claude.visuals.module.Module;
import dev.claude.visuals.module.Modules;
import java.util.List;

/** Built-in presets; they only switch modules on and off. */
final class Presets {
    private Presets() {}

    static void performance() {
        set(false, Modules.ATMOSPHERE, Modules.SKY, Modules.TARGET_ESP, Modules.TRAILS, Modules.FIREFLIES,
                Modules.PETALS, Modules.JUMP_CIRCLES, Modules.HIT_SPARKS, Modules.CHINA_HAT);
        set(true, Modules.FPS_BOOST, Modules.NO_RENDER);
    }

    static void beauty() {
        set(true, Modules.ATMOSPHERE, Modules.SKY, Modules.TARGET_ESP, Modules.HIT_SPARKS, Modules.JUMP_CIRCLES,
                Modules.BLOCK_OUTLINE, Modules.TARGET, Modules.CROSSHAIR, Modules.KILL_EFFECT);
        set(false, Modules.FPS_BOOST);
    }

    private static void set(boolean on, Module... modules) {
        for (Module m : List.of(modules)) m.enabled = on;
    }
}
