package dev.claude.visuals.test;

import dev.claude.visuals.screen.ClickGuiScreen;
import dev.claude.visuals.screen.MainMenuScreen;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;

/** Boots a real world and takes screenshots. */
public class SmokeTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        context.setScreen(MainMenuScreen::new);
        context.waitTicks(80);
        context.takeScreenshot("menu");
        {
            context.setScreen(ClickGuiScreen::new);
            context.waitTicks(10);
            context.runOnClient(client -> {
                try {
                    var field = ClickGuiScreen.class.getDeclaredField("configTab");
                    field.setAccessible(true);
                    field.set(null, true);
                } catch (ReflectiveOperationException e) {
                    throw new AssertionError(e);
                }
            });
            context.waitTicks(20);
            context.takeScreenshot("configs");
            context.setScreen(() -> null);
        }
    }
}
