package dev.claude.visuals.module;

import dev.claude.visuals.mixin.OverlayTextureAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;

/** Recolours the red flash of a hurt entity by editing the overlay texture. */
public final class HitColorModule extends Module {
    private static final int VANILLA = 0xB2FF0000;

    private final Setting color = add(Setting.color("color", "Цвет", 0, Theme.ACCENTS.length));
    private final Setting strength = add(Setting.slider("strength", "Яркость, %", 50, 10, 90, 5));
    private int current = VANILLA;

    HitColorModule() {
        super("hitcolor", "Hit Color", "Цвет вспышки от удара", Category.VISUALS, false);
    }

    public void tick(MinecraftClient mc) {
        int alpha = Math.round(255 * (1 - strength.value / 100f));
        int wanted = enabled ? (alpha << 24) | (Theme.ACCENTS[(int) color.value] & 0xFFFFFF) : VANILLA;
        if (wanted == current) return;
        NativeImageBackedTexture texture =
                ((OverlayTextureAccessor) mc.gameRenderer.getOverlayTexture()).claudevisuals$texture();
        NativeImage image = texture.getImage();
        if (image == null) return;
        for (int y = 0; y < 8; y++) {
            for (int x = 0; x < 16; x++) image.setColorArgb(x, y, wanted);
        }
        texture.upload();
        current = wanted;
    }
}
