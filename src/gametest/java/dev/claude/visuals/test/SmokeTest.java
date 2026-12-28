package dev.claude.visuals.test;

import dev.claude.visuals.module.Module;
import dev.claude.visuals.module.Modules;
import dev.claude.visuals.screen.ClickGuiScreen;
import dev.claude.visuals.screen.MainMenuScreen;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

/** Boots a real world and takes screenshots. */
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
            server.runCommand("item replace entity @a hotbar.1 with minecraft:golden_apple 12");
            server.runCommand("item replace entity @a hotbar.2 with minecraft:bow[damage=200]");
            server.runCommand("item replace entity @a weapon.offhand with minecraft:torch 32");
            server.runCommand("item replace entity @a armor.chest with minecraft:diamond_chestplate");
            server.runCommand("xp set @a 17 levels");
            server.runCommand("scoreboard objectives add t dummy {text:\"Claude Server\",color:\"gold\"}");
            server.runCommand("scoreboard objectives setdisplay sidebar t");
            server.runCommand("scoreboard players set Kills t 7");
            server.runCommand("scoreboard players set Coins t 1250");
            server.runCommand("execute at @p run tp @p ~ ~ ~ 0 30");
            server.runCommand("execute at @p run summon minecraft:zombie ^ ^ ^3 {NoAI:1b,Silent:1b}");
            server.runCommand("execute at @p run summon item ~1 ~ ~2 {Item:{id:\"minecraft:diamond_pickaxe\",count:1},PickupDelay:32767}");
            server.runCommand("execute at @p run summon item ~-1 ~ ~2 {Item:{id:\"minecraft:grass_block\",count:1},PickupDelay:32767}");
            context.runOnClient(client -> {
                for (Module m : new Module[] {Modules.HOTBAR, Modules.SCOREBOARD, Modules.ITEM_PHYSICS,
                        Modules.HIT_COLOR, Modules.TIME, Modules.DAMAGE_NUMBERS, Modules.KILL_EFFECT,
                        Modules.NO_RENDER, Modules.FPS_BOOST, Modules.FULLBRIGHT}) {
                    m.enabled = true;
                }
                Modules.TIME.settings.get(0).value = 3;
                Modules.HIT_COLOR.settings.get(0).value = 3;
            });
            context.waitTicks(60);
            context.takeScreenshot("play");

            server.runCommand("damage @e[type=zombie,limit=1] 5");
            context.waitTicks(4);
            context.takeScreenshot("hit");
            context.waitTicks(20);
            server.runCommand("damage @e[type=zombie,limit=1] 100");
            context.waitTicks(5);
            context.takeScreenshot("kill");

            context.setScreen(ClickGuiScreen::new);
            context.waitTicks(20);
            context.takeScreenshot("gui");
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
