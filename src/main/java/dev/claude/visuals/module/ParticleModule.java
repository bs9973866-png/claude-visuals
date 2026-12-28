package dev.claude.visuals.module;

/** A module with a single "how many" slider. */
public final class ParticleModule extends Module {
    public final Setting amount;

    ParticleModule(String id, String name, String description, int def, int min, int max, int step) {
        super(id, name, description, Category.WORLD, false);
        amount = add(Setting.slider("amount", "Количество", def, min, max, step));
    }
}
