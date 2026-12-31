package dev.cinder.test;

import dev.cinder.module.Module;
import dev.cinder.module.Modules;
import dev.cinder.screen.WardrobeScreen;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.option.Perspective;

/** Screenshots of the menu, HUD and ClickGUI. */
public class SmokeTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            world.getClientWorld().waitForChunksRender();
            var server = world.getServer();
            server.runCommand("time set noon");
            server.runCommand("item replace entity @a weapon.mainhand with minecraft:diamond_sword");
            server.runCommand("execute at @p run tp @p ~ ~ ~ 0 10");
            context.runOnClient(client -> {
                for (Module m : Modules.ALL) {
                    m.enabled = false;
                }
                Modules.COSMETICS.enabled = true;
                Modules.COSMETICS.hat.value = 2;
                Modules.COSMETICS.wings.value = 1;
                Modules.COSMETICS.pet.value = 1;
                Modules.COSMETICS.cape.value = 1;
            });
            context.waitTicks(40);
            context.setScreen(() -> new WardrobeScreen(null));
            context.waitTicks(30);
            context.takeScreenshot("theme");
            context.setScreen(() -> null);
            context.runOnClient(client -> client.options.setPerspective(Perspective.THIRD_PERSON_BACK));
            context.waitTicks(30);
            context.takeScreenshot("back");
            context.runOnClient(client -> client.options.setPerspective(Perspective.THIRD_PERSON_FRONT));
            context.waitTicks(20);
            context.takeScreenshot("front");
        }
    }
}
