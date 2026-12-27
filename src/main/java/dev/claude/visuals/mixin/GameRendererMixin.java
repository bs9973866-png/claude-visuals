package dev.claude.visuals.mixin;

import dev.claude.visuals.module.Modules;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void claudevisuals$zoom(Camera camera, float tickProgress, boolean changingFov,
            CallbackInfoReturnable<Float> cir) {
        // changingFov is false for the hand, which must not zoom.
        if (changingFov) cir.setReturnValue(cir.getReturnValueF() / Modules.ZOOM.factor());
    }
}
