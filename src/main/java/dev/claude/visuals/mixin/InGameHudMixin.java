package dev.claude.visuals.mixin;

import dev.claude.visuals.hud.HudRenderer;
import dev.claude.visuals.module.Modules;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.Entity;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public class InGameHudMixin {
    @Inject(method = "render", at = @At("TAIL"))
    private void claudevisuals$render(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        HudRenderer.render(context);
    }

    // require = 0: if the method ever changes, keep the vanilla crosshair instead of crashing.
    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true, require = 0)
    private void claudevisuals$crosshair(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        if (Modules.CROSSHAIR.enabled && MinecraftClient.getInstance().options.getPerspective().isFirstPerson()) {
            ci.cancel();
        }
    }

    @Inject(method = "renderMainHud", at = @At("HEAD"), cancellable = true)
    private void claudevisuals$mainHud(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        if (Modules.HOTBAR.replacesVanilla()) ci.cancel();
    }

    @Inject(method = "renderScoreboardSidebar(Lnet/minecraft/client/gui/DrawContext;"
            + "Lnet/minecraft/scoreboard/ScoreboardObjective;)V", at = @At("HEAD"), cancellable = true)
    private void claudevisuals$scoreboard(DrawContext context, ScoreboardObjective objective, CallbackInfo ci) {
        if (Modules.SCOREBOARD.enabled) ci.cancel();
    }

    @Inject(method = "renderOverlay", at = @At("HEAD"), cancellable = true)
    private void claudevisuals$overlay(DrawContext context, Identifier texture, float opacity, CallbackInfo ci) {
        if (Modules.NO_RENDER.hides(Modules.NO_RENDER.overlays)) ci.cancel();
    }

    @Inject(method = "renderNauseaOverlay", at = @At("HEAD"), cancellable = true)
    private void claudevisuals$nausea(DrawContext context, float strength, CallbackInfo ci) {
        if (Modules.NO_RENDER.hides(Modules.NO_RENDER.nausea)) ci.cancel();
    }

    @Inject(method = "renderPortalOverlay", at = @At("HEAD"), cancellable = true)
    private void claudevisuals$portal(DrawContext context, float strength, CallbackInfo ci) {
        if (Modules.NO_RENDER.hides(Modules.NO_RENDER.nausea)) ci.cancel();
    }

    @Inject(method = "renderVignetteOverlay", at = @At("HEAD"), cancellable = true)
    private void claudevisuals$vignette(DrawContext context, Entity entity, CallbackInfo ci) {
        if (Modules.NO_RENDER.hides(Modules.NO_RENDER.vignette)) ci.cancel();
    }

    @Inject(method = "renderBossBarHud", at = @At("HEAD"), cancellable = true)
    private void claudevisuals$bossBar(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        if (Modules.NO_RENDER.hides(Modules.NO_RENDER.bossBar)) ci.cancel();
    }
}
