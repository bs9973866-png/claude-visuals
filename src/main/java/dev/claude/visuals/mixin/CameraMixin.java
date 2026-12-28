package dev.claude.visuals.mixin;

import dev.claude.visuals.pvp.Freelook;
import net.minecraft.client.render.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(Camera.class)
public class CameraMixin {
    @ModifyArgs(method = "update", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/Camera;setRotation(FF)V"))
    private void claudevisuals$freelook(Args args) {
        if (Freelook.active) {
            args.set(0, Freelook.yaw);
            args.set(1, Freelook.pitch);
        }
    }
}
