package dev.cinder.mixin;

import dev.cinder.module.Modules;
import dev.cinder.pvp.Combat;
import dev.cinder.pvp.Data;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayerInteractionManager.class)
public class InteractionMixin {
    @Inject(method = "attackEntity", at = @At("HEAD"), cancellable = true)
    private void cinder$attack(PlayerEntity player, Entity target, CallbackInfo ci) {
        if (Modules.FRIENDS.enabled && Modules.FRIENDS.noHit() && target instanceof PlayerEntity other
                && Data.isFriend(other.getName().getString())) {
            ci.cancel();
            return;
        }
        Combat.attack(player, target);
    }
}
