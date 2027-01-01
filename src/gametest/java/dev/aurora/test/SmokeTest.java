package dev.aurora.test;

import dev.aurora.lyrics.Lyrics;
import dev.aurora.module.Module;
import dev.aurora.module.Modules;
import dev.aurora.screen.ClickGuiScreen;
import dev.aurora.screen.MainMenuScreen;
import java.nio.file.Files;
import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

/** Screenshots of the menu, the world effects and the music window. */
public class SmokeTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        context.setScreen(MainMenuScreen::new);
        context.waitTicks(60);
        context.takeScreenshot("menu");
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            world.getClientWorld().waitForChunksRender();
            var server = world.getServer();
            server.runCommand("time set 13000");
            server.runCommand("item replace entity @a weapon.mainhand with minecraft:diamond_sword");
            server.runCommand("execute at @p run tp @p ~ ~ ~ 0 24");
            server.runCommand("execute at @p run summon minecraft:pig ~ ~ ~2.6 {NoAI:1b,Silent:1b}");
            context.runOnClient(client -> {
                for (Module m : Modules.ALL) {
                    m.enabled = false;
                }
                for (Module m : new Module[] {Modules.WATERMARK, Modules.LYRICS, Modules.TARGET_ESP, Modules.TARGET,
                        Modules.BLOCK_OUTLINE, Modules.FIREFLIES, Modules.CHINA_HAT}) {
                    m.enabled = true;
                }
                Modules.TARGET_ESP.mode.value = 1;
                Lyrics.play("demo");
            });
            context.waitTicks(110);
            context.takeScreenshot("world");
            context.runOnClient(client -> {
                Modules.TARGET_ESP.mode.value = 0;
                Modules.NOTIFICATIONS.enabled = true;
                dev.aurora.hud.Notifications.push(Modules.TARGET_ESP);
            });
            context.waitTicks(12);
            context.takeScreenshot("toast");

            context.setScreen(ClickGuiScreen::new);
            context.runOnClient(client -> {
                try {
                    var window = ClickGuiScreen.class.getDeclaredField("window");
                    window.setAccessible(true);
                    window.set(null, "music");
                    var songs = ClickGuiScreen.class.getDeclaredField("songs");
                    songs.setAccessible(true);
                    songs.set(client.currentScreen, List.of("demo"));
                } catch (ReflectiveOperationException e) {
                    throw new AssertionError(e);
                }
            });
            context.waitTicks(20);
            context.takeScreenshot("gui");
            context.setScreen(() -> null);

            // A real sound file goes through the decoder and OpenAL.
            context.runOnClient(client -> {
                Lyrics.stop();
                try (var in = SmokeTest.class.getResourceAsStream("/tone.ogg")) {
                    Files.write(Lyrics.folder().resolve("demo.ogg"), in.readAllBytes());
                } catch (java.io.IOException e) {
                    throw new AssertionError(e);
                }
                Lyrics.play("demo");
            });
            context.waitTicks(40);
            context.runOnClient(client ->
                    System.out.println("BENCH audio song=" + Lyrics.current() + " time=" + Lyrics.time()));

            // The MP3 library must be inside the mod, and the lyrics database must answer.
            context.runOnClient(client -> {
                try (var in = SmokeTest.class.getResourceAsStream("/tone.mp3")) {
                    var file = Lyrics.folder().resolve("tone.mp3");
                    Files.write(file, in.readAllBytes());
                    var decode = Class.forName("dev.aurora.lyrics.Audio")
                            .getDeclaredMethod("decode", java.nio.file.Path.class);
                    decode.setAccessible(true);
                    Object pcm = decode.invoke(null, file);
                    for (String part : new String[] {"samples", "channels", "rate"}) {
                        var get = pcm.getClass().getDeclaredMethod(part);
                        get.setAccessible(true);
                        System.out.println("BENCH mp3 " + part + "=" + get.invoke(pcm));
                    }
                    String text = dev.aurora.lyrics.Fetch.find("Rick Astley - Never Gonna Give You Up.mp3");
                    System.out.println("BENCH lrclib lines=" + (text == null ? 0 : text.lines().count()));
                } catch (Exception e) {
                    System.out.println("BENCH failed " + e + " " + e.getCause());
                }
            });
        }
    }
}
