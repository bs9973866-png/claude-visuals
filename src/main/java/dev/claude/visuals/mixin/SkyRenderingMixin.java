package dev.claude.visuals.mixin;

import dev.claude.visuals.module.Modules;
import dev.claude.visuals.module.Theme;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.SkyRendering;
import net.minecraft.client.render.state.SkyRenderState;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SkyRendering.class)
public class SkyRenderingMixin {
    @Inject(method = "updateRenderState", at = @At("TAIL"))
    private void claudevisuals$sky(ClientWorld world, float tickProgress, Camera camera, SkyRenderState state,
            CallbackInfo ci) {
        if (!Modules.SKY.enabled || world.getRegistryKey() != World.OVERWORLD) return;
        float t = Modules.SKY.strength.value / 100f;
        state.skyColor = Theme.mix(state.skyColor, 0xFF000000 | Modules.SKY.sky(), t);
        if (Modules.SKY.stars.on()) state.starBrightness = Math.max(state.starBrightness, 0.8f * t);
    }
}
