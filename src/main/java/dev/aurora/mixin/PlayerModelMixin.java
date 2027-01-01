package dev.aurora.mixin;

import dev.aurora.cosmetic.Emotes;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntityModel.class)
public class PlayerModelMixin {
    @Inject(method = "setAngles(Lnet/minecraft/client/render/entity/state/PlayerEntityRenderState;)V",
            at = @At("TAIL"))
    private void aurora$emote(PlayerEntityRenderState state, CallbackInfo ci) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (Emotes.playing() && mc.player != null && state.id == mc.player.getId()) {
            Emotes.pose((BipedEntityModel<?>) (Object) this);
        }
    }
}
