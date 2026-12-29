package dev.cinder.mixin;

import dev.cinder.module.Modules;
import net.minecraft.client.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mouse.class)
public class MouseMixin {
    @Inject(method = "onMouseScroll", at = @At("HEAD"), cancellable = true)
    private void cinder$zoomScroll(long window, double horizontal, double vertical, CallbackInfo ci) {
        if (Modules.ZOOM.scroll(vertical)) ci.cancel();
    }
}
