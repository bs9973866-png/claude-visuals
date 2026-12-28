package dev.claude.visuals.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.GameOptions;
import net.minecraft.particle.ParticlesMode;

/** Lowers the costly video options and restores them when switched off. */
public final class FpsBoostModule extends Module {
    private final Setting clouds = add(Setting.toggle("clouds", "Без облаков", true));
    private final Setting shadows = add(Setting.toggle("shadows", "Без теней существ", true));
    private final Setting particles = add(Setting.toggle("particles", "Минимум частиц", true));
    private final Setting blend = add(Setting.toggle("blend", "Без смешения биомов", true));
    private final Setting entities = add(Setting.toggle("entities", "Ближе прорисовка мобов", true));
    public final Setting lightFx = add(Setting.toggle("lightFx", "Облегчить наши эффекты", true));

    // Values to restore; saved in the config so they survive a restart.
    private final Setting applied = add(Setting.hidden("applied", 0, 1, 1));
    private final Setting oldClouds = add(Setting.hidden("oldClouds", 0, 10, 1));
    private final Setting oldShadows = add(Setting.hidden("oldShadows", 0, 1, 1));
    private final Setting oldParticles = add(Setting.hidden("oldParticles", 0, 10, 1));
    private final Setting oldBlend = add(Setting.hidden("oldBlend", 0, 7, 1));
    private final Setting oldEntities = add(Setting.hidden("oldEntities", 0.5f, 5, 0.25f));

    FpsBoostModule() {
        super("fpsboost", "FPS Boost", "Лёгкие настройки графики", Category.MISC, false);
    }

    public boolean light() {
        return enabled && lightFx.on();
    }

    public void tick(MinecraftClient mc) {
        GameOptions o = mc.options;
        if (enabled && !applied.on()) {
            oldClouds.value = o.getCloudRenderMode().getValue().ordinal();
            oldShadows.value = o.getEntityShadows().getValue() ? 1 : 0;
            oldParticles.value = o.getParticles().getValue().ordinal();
            oldBlend.value = o.getBiomeBlendRadius().getValue();
            oldEntities.value = o.getEntityDistanceScaling().getValue().floatValue();
            applied.value = 1;
            if (clouds.on()) o.getCloudRenderMode().setValue(CloudRenderMode.OFF);
            if (shadows.on()) o.getEntityShadows().setValue(false);
            if (particles.on()) o.getParticles().setValue(ParticlesMode.MINIMAL);
            if (blend.on()) o.getBiomeBlendRadius().setValue(0);
            if (entities.on()) o.getEntityDistanceScaling().setValue(0.5);
        } else if (!enabled && applied.on()) {
            o.getCloudRenderMode().setValue(CloudRenderMode.values()[(int) oldClouds.value]);
            o.getEntityShadows().setValue(oldShadows.on());
            o.getParticles().setValue(ParticlesMode.values()[(int) oldParticles.value]);
            o.getBiomeBlendRadius().setValue((int) oldBlend.value);
            o.getEntityDistanceScaling().setValue((double) oldEntities.value);
            applied.value = 0;
        }
    }
}
