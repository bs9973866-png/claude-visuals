package dev.cinder.mixin;

import dev.cinder.module.Modules;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ClientWorld.class)
public class ClientWorldMixin {
    /** Second long argument is the time of day. */
    @ModifyVariable(method = "setTime", at = @At("HEAD"), ordinal = 1, argsOnly = true)
    private long cinder$time(long timeOfDay) {
        return Modules.TIME.enabled ? Modules.TIME.time() : timeOfDay;
    }
}
