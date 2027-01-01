package dev.aurora.mixin;

import dev.aurora.module.Modules;
import net.minecraft.block.enums.CameraSubmersionType;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.fog.FogRenderer;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.world.World;
import org.joml.Vector4f;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FogRenderer.class)
public class FogRendererMixin {
    @Inject(method = "getFogColor", at = @At("RETURN"))
    private void aurora$fog(Camera camera, float tickProgress, ClientWorld world, int viewDistance,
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

    // Environmental and render-distance fog start/end.
    private static final String APPLY = "applyFog(Ljava/nio/ByteBuffer;ILorg/joml/Vector4f;FFFFFF)V";

    @ModifyVariable(method = APPLY, at = @At("HEAD"), ordinal = 0, argsOnly = true)
    private float aurora$envStart(float value) {
        return aurora$far(value);
    }

    @ModifyVariable(method = APPLY, at = @At("HEAD"), ordinal = 1, argsOnly = true)
    private float aurora$envEnd(float value) {
        return aurora$far(value);
    }

    @ModifyVariable(method = APPLY, at = @At("HEAD"), ordinal = 2, argsOnly = true)
    private float aurora$viewStart(float value) {
        return aurora$far(value);
    }

    @ModifyVariable(method = APPLY, at = @At("HEAD"), ordinal = 3, argsOnly = true)
    private float aurora$viewEnd(float value) {
        return aurora$far(value);
    }

    @Unique
    private float aurora$far(float value) {
        if (!Modules.NO_RENDER.hides(Modules.NO_RENDER.fog)) return value;
        // Also runs from the FogRenderer constructor, before gameRenderer is assigned.
        GameRenderer renderer = MinecraftClient.getInstance().gameRenderer;
        if (renderer == null) return value;
        CameraSubmersionType in = renderer.getCamera().getSubmersionType();
        if (in == CameraSubmersionType.WATER || in == CameraSubmersionType.LAVA
                || in == CameraSubmersionType.POWDER_SNOW) return value;
        return 100000f + value;
    }
}
