package dev.claude.visuals.mixin;

import dev.claude.visuals.ClaudeVisuals;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftClient.class)
public class MinecraftClientMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void claudevisuals$tick(CallbackInfo ci) {
        ClaudeVisuals.tick((MinecraftClient) (Object) this);
    }
}
