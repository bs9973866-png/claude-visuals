package dev.claude.visuals.mixin;

import dev.claude.visuals.module.Modules;
import dev.claude.visuals.module.ViewModelModule;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public class HeldItemRendererMixin {
    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    private void claudevisuals$before(AbstractClientPlayerEntity player, float tickProgress, float pitch, Hand hand,
            float swingProgress, ItemStack item, float equipProgress, MatrixStack matrices,
            OrderedRenderCommandQueue queue, int light, CallbackInfo ci) {
        matrices.push();
        ViewModelModule vm = Modules.VIEWMODEL;
        if (!vm.enabled) return;
        boolean main = hand == Hand.MAIN_HAND;
        Arm arm = main ? player.getMainArm() : player.getMainArm().getOpposite();
        vm.apply(matrices, main ? vm.main : vm.off, arm == Arm.RIGHT ? 1 : -1);
    }

    @Inject(method = "renderFirstPersonItem", at = @At("RETURN"))
    private void claudevisuals$after(AbstractClientPlayerEntity player, float tickProgress, float pitch, Hand hand,
            float swingProgress, ItemStack item, float equipProgress, MatrixStack matrices,
            OrderedRenderCommandQueue queue, int light, CallbackInfo ci) {
        matrices.pop();
    }

    @Inject(method = "swingArm", at = @At("HEAD"), cancellable = true)
    private void claudevisuals$swing(float swingProgress, MatrixStack matrices, int armX, Arm arm, CallbackInfo ci) {
        if (!Modules.SWING.enabled) return;
        Modules.SWING.apply(matrices, swingProgress, arm == Arm.RIGHT ? 1 : -1);
        ci.cancel();
    }

    @Inject(method = "applyEquipOffset", at = @At("HEAD"), cancellable = true)
    private void claudevisuals$equip(MatrixStack matrices, Arm arm, float equipProgress, CallbackInfo ci) {
        if (!Modules.SWING.enabled || !Modules.SWING.noDip.on()) return;
        matrices.translate((arm == Arm.RIGHT ? 1 : -1) * 0.56f, -0.52f, -0.72f);
        ci.cancel();
    }
}
