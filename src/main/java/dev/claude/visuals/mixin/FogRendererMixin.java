package dev.claude.visuals.mixin;

import dev.claude.visuals.module.Modules;
import net.minecraft.block.enums.CameraSubmersionType;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.fog.FogRenderer;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.world.World;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FogRenderer.class)
public class FogRendererMixin {
    @Inject(method = "getFogColor", at = @At("RETURN"))
    private void claudevisuals$fog(Camera camera, float tickProgress, ClientWorld world, int viewDistance,
            float skyDarkness, CallbackInfoReturnable<Vector4f> cir) {
        if (!Modules.SKY.enabled || world.getRegistryKey() != World.OVERWORLD) return;
        CameraSubmersionType in = camera.getSubmersionType();
        if (in == CameraSubmersionType.WATER || in == CameraSubmersionType.LAVA
                || in == CameraSubmersionType.POWDER_SNOW) return;
        float t = Modules.SKY.strength.value / 100f;
        int fog = Modules.SKY.fog();
        Vector4f c = cir.getReturnValue();
        c.x += (((fog >> 16) & 255) / 255f - c.x) * t;
        c.y += (((fog >> 8) & 255) / 255f - c.y) * t;
        c.z += ((fog & 255) / 255f - c.z) * t;
    }
}
