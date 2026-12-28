package dev.claude.visuals.mixin;

import dev.claude.visuals.module.Modules;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.ItemEntityRenderer;
import net.minecraft.client.render.entity.state.ItemEntityRenderState;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.random.Random;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Dropped items lie still on the ground instead of spinning. */
@Mixin(ItemEntityRenderer.class)
public class ItemEntityRendererMixin {
    @Shadow
    @Final
    private Random random;

    @Inject(method = "render(Lnet/minecraft/client/render/entity/state/ItemEntityRenderState;"
            + "Lnet/minecraft/client/util/math/MatrixStack;"
            + "Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;"
            + "Lnet/minecraft/client/render/state/CameraRenderState;)V", at = @At("HEAD"), cancellable = true)
    private void claudevisuals$lie(ItemEntityRenderState state, MatrixStack matrices, OrderedRenderCommandQueue queue,
            CameraRenderState camera, CallbackInfo ci) {
        if (!Modules.ITEM_PHYSICS.enabled || state.itemRenderState.isEmpty()) return;
        Box box = state.itemRenderState.getModelBoundingBox();
        boolean flat = box.getLengthZ() < 0.1;
        matrices.push();
        matrices.translate(0, flat ? box.getLengthZ() / 2 + 0.01 : -box.minY + 0.005, 0);
        matrices.multiply(new Quaternionf().rotationY(state.uniqueOffset));
        if (flat) {
            matrices.multiply(new Quaternionf().rotationX((float) (Math.PI / 2)));
            matrices.translate(-box.getCenter().x, -box.getCenter().y, -box.getCenter().z);
        }
        ItemEntityRenderer.render(matrices, queue, state.light, state, random);
        matrices.pop();
        ci.cancel();
    }
}
