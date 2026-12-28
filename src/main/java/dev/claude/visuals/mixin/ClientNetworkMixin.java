package dev.claude.visuals.mixin;

import dev.claude.visuals.pvp.Combat;
import dev.claude.visuals.pvp.Tps;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldTimeUpdateS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public class ClientNetworkMixin {
    // TAIL is only reached on the client thread.
    @Inject(method = "onEntityStatus", at = @At("TAIL"))
    private void claudevisuals$status(EntityStatusS2CPacket packet, CallbackInfo ci) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (packet.getStatus() == 35 && mc.world != null) Combat.totem(packet.getEntity(mc.world));
    }

    @Inject(method = "onWorldTimeUpdate", at = @At("TAIL"))
    private void claudevisuals$time(WorldTimeUpdateS2CPacket packet, CallbackInfo ci) {
        Tps.packet();
    }
}
