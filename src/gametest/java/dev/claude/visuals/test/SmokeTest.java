package dev.claude.visuals.test;

import dev.claude.visuals.module.Module;
import dev.claude.visuals.module.Modules;
import dev.claude.visuals.screen.ClickGuiScreen;
import dev.claude.visuals.screen.HandEditorScreen;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.option.Perspective;

/** Boots a real world with every module on and takes screenshots. */
public class SmokeTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            world.getClientWorld().waitForChunksRender();
            world.getServer().runCommand("time set noon");
            world.getServer().runCommand("item replace entity @a weapon.mainhand with minecraft:diamond_sword");
            world.getServer().runCommand("item replace entity @a weapon.offhand with minecraft:shield");
            world.getServer().runCommand("execute at @p run tp @p ~ ~ ~ 0 20");
            world.getServer().runCommand("execute at @p run summon minecraft:zombie ^ ^ ^2.2 {NoAI:1b,Silent:1b}");
            context.runOnClient(client -> {
                for (Module m : Modules.ALL) m.enabled = true;
            });
            context.runOnClient(client -> {
                Modules.ATMOSPHERE.enabled = false;
                Modules.TARGET_ESP.enabled = false;
            });
            world.getServer().runCommand("kill @e[type=zombie]");
            world.getServer().runCommand("execute at @p run tp @p ~ ~ ~ 0 -25");
            context.waitTicks(100);
            context.takeScreenshot("sky");

            context.runOnClient(client -> Modules.SKY.preset.value = 1);
            context.waitTicks(20);
            context.takeScreenshot("sunset");

            world.getServer().runCommand("execute at @p run tp @p ~ ~ ~ 30 50");
            context.waitTicks(30);
            context.takeScreenshot("outline");

            context.setScreen(ClickGuiScreen::new);
            context.waitTicks(20);
            context.takeScreenshot("gui");
            context.setScreen(() -> null);
        }
    }
}
