package dev.claude.visuals.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;

/** A client-side night vision effect. Some servers forbid this. */
public final class FullbrightModule extends Module {
    private boolean given;

    FullbrightModule() {
        super("fullbright", "Fullbright", "Светло в темноте", Category.VISUALS, false);
    }

    public void tick(MinecraftClient mc) {
        if (mc.player == null) return;
        if (enabled) {
            if (!mc.player.hasStatusEffect(StatusEffects.NIGHT_VISION)) {
                mc.player.addStatusEffect(
                        new StatusEffectInstance(StatusEffects.NIGHT_VISION, -1, 0, false, false, false));
                given = true;
            }
        } else if (given) {
            mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
            given = false;
        }
    }
}
