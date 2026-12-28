package dev.claude.visuals.test;

import dev.claude.visuals.hud.HudRenderer;
import dev.claude.visuals.module.Module;
import dev.claude.visuals.module.Modules;
import dev.claude.visuals.world.WorldFx;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

/** Measures the CPU cost of the mod's rendering in a real world. */
public class SmokeTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        context.setScreen(dev.claude.visuals.screen.MainMenuScreen::new);
        context.waitTicks(80);
        context.takeScreenshot("menu");
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            context.waitTicks(100);
            context.runOnClient(client -> client.options.getViewDistance().setValue(8));
            context.waitTicks(400);
            world.getServer().runCommand("execute at @p run tp @p ~ ~ ~ 0 15");
            context.runOnClient(client -> {
                for (Module m : Modules.ALL) {
                    if (m != Modules.FPS_BOOST && m != Modules.NO_RENDER) m.enabled = true;
                }
            });
            context.waitTicks(300);
            bench(context, "all");
            context.takeScreenshot("mods");
            world.getServer().runCommand("execute at @p run tp @p ~ ~ ~ 135 45");
            context.waitTicks(60);
            bench(context, "turned");
            context.takeScreenshot("far");
        }
    }

    private static void bench(ClientGameTestContext context, String name) {
        long[] sum = new long[4];
        for (int i = 0; i < 100; i++) {
            context.waitTicks(1);
            context.runOnClient(client -> {
                sum[0] += WorldFx.nanos;
                sum[1] += HudRenderer.nanos;
                sum[2] += WorldFx.vertices;
                sum[3] = Math.max(sum[3], WorldFx.nanos);
            });
        }
        System.out.println(String.format("BENCH %s world=%.2fms worst=%.2fms hud=%.2fms verts=%d", name, sum[0] / 1e8,
                sum[3] / 1e6, sum[1] / 1e8, sum[2] / 100));
    }
}
