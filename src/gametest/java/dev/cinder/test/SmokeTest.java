package dev.cinder.test;

import dev.cinder.module.Module;
import dev.cinder.module.Modules;
import dev.cinder.module.Theme;
import dev.cinder.screen.ClickGuiScreen;
import dev.cinder.screen.MainMenuScreen;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

/** Screenshots of the menu, HUD and ClickGUI. */
public class SmokeTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        context.setScreen(MainMenuScreen::new);
        context.waitTicks(80);
        context.takeScreenshot("menu");
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            world.getClientWorld().waitForChunksRender();
            var server = world.getServer();
            server.runCommand("item replace entity @a weapon.mainhand with minecraft:diamond_sword");
            server.runCommand("item replace entity @a hotbar.1 with minecraft:ender_pearl 9");
            server.runCommand("execute at @p run tp @p ~ ~ ~ 0 15");
            server.runCommand("execute at @p run summon minecraft:pig ^ ^ ^3 {NoAI:1b,Silent:1b}");
            context.runOnClient(client -> {
                for (Module m : new Module[] {Modules.COOLDOWNS, Modules.COUNTERS, Modules.STATS, Modules.TPS,
                        Modules.HOTBAR, Modules.KEYSTROKES, Modules.LIST, Modules.WATERMARK}) {
                    m.enabled = true;
                }
            });
            context.waitTicks(60);
            context.takeScreenshot("hud");

            context.setScreen(ClickGuiScreen::new);
            context.runOnClient(client -> set("expanded", Modules.COOLDOWNS));
            context.waitTicks(20);
            context.takeScreenshot("gui");
            context.runOnClient(client -> {
                Theme.ACCENT.value = 0x3D8BFF;
                Theme.ACCENT2.value = 0x2EE6C8;
                set("window", "theme");
                set("openColor", Theme.ACCENT);
            });
            context.waitTicks(20);
            context.takeScreenshot("theme");
            context.setScreen(() -> null);
        }
    }

    private static void set(String name, Object value) {
        try {
            var field = ClickGuiScreen.class.getDeclaredField(name);
            field.setAccessible(true);
            Object screen = net.minecraft.client.MinecraftClient.getInstance().currentScreen;
            field.set(java.lang.reflect.Modifier.isStatic(field.getModifiers()) ? null : screen, value);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
    }
}
