package dev.claude.visuals.test;

import dev.claude.visuals.module.Module;
import dev.claude.visuals.module.Modules;
import dev.claude.visuals.screen.ClickGuiScreen;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

/** Boots a real world and exercises the PvP and utility modules. */
public class SmokeTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        context.setScreen(dev.claude.visuals.screen.MainMenuScreen::new);
        context.waitTicks(80);
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            world.getClientWorld().waitForChunksRender();
            var server = world.getServer();
            server.runCommand("item replace entity @a weapon.mainhand with minecraft:diamond_sword");
            server.runCommand("item replace entity @a weapon.offhand with minecraft:totem_of_undying");
            server.runCommand("item replace entity @a hotbar.1 with minecraft:ender_pearl 9");
            server.runCommand("item replace entity @a inventory.0 with minecraft:golden_apple 12");
            server.runCommand("item replace entity @a inventory.1 with minecraft:arrow 40");
            server.runCommand("item replace entity @a armor.chest with minecraft:diamond_chestplate[damage=500]");
            server.runCommand("effect give @a minecraft:strength 9");
            server.runCommand("execute at @p run tp @p ~ ~ ~ 0 25");
            server.runCommand("execute at @p run summon minecraft:pig ^ ^ ^2 {NoAI:1b,Silent:1b}");
            server.runCommand("execute at @p run summon minecraft:tnt ~2 ~ ~4 {fuse:600}");
            context.runOnClient(client -> {
                for (Module m : new Module[] {Modules.COOLDOWNS, Modules.COUNTERS, Modules.WARNINGS, Modules.COMBO,
                        Modules.STATS, Modules.TPS, Modules.INVENTORY, Modules.HIT_SOUND, Modules.CHAT,
                        Modules.WAYPOINTS, Modules.TNT_TIMER, Modules.TOGGLE_SPRINT, Modules.TOGGLE_SNEAK,
                        Modules.STREAMER, Modules.DEATH_POINT}) {
                    m.enabled = true;
                }
                Modules.STATS.settings.get(0).value = 1;
                client.player.networkHandler.sendChatCommand("cv wp add Base");
                client.player.networkHandler.sendChatCommand("cv friend add Steve");
            });
            server.runCommand("say hello");
            server.runCommand("say hello");
            context.waitTicks(40);
            context.getInput().pressKey(options -> options.useKey);
            context.runOnClient(client -> client.interactionManager.attackEntity(client.player,
                    java.util.stream.StreamSupport.stream(client.world.getEntities().spliterator(), false)
                            .filter(e -> e instanceof net.minecraft.entity.passive.PigEntity).findFirst().orElseThrow()));
            context.waitTicks(3);
            context.takeScreenshot("pvp");
            server.runCommand("execute at @p run tp @p ~ ~ ~-6 0 20");
            context.waitTicks(30);
            context.takeScreenshot("marks");
            context.setScreen(ClickGuiScreen::new);
            context.runOnClient(client -> {
                try {
                    var field = ClickGuiScreen.class.getDeclaredField("category");
                    field.setAccessible(true);
                    field.set(null, dev.claude.visuals.module.Category.UTIL);
                } catch (ReflectiveOperationException e) {
                    throw new AssertionError(e);
                }
            });
            context.waitTicks(20);
            context.takeScreenshot("gui");
            context.setScreen(() -> new net.minecraft.client.gui.screen.ingame.InventoryScreen(
                    net.minecraft.client.MinecraftClient.getInstance().player));
            context.waitTicks(10);
            context.takeScreenshot("inv");
            context.setScreen(() -> null);
        }
    }
}
