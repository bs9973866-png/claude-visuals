package dev.aurora.lyrics;

import dev.aurora.Input;
import dev.aurora.hud.Notifications;
import dev.aurora.module.Modules;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;

/**
 * The player's own songs in config/aurora/lyrics: name.mp3 or name.ogg, with the timed
 * text in name.lrc. A missing text is downloaded by the song's name.
 */
public final class Lyrics {
    private Lyrics() {}

    /** Our own few lines, so the feature can be tried without any files. */
    private static final String DEMO = """
            [00:00.50]Свет над тихой водой
            [00:04.00]небо рисует зелёным
            [00:07.50]эта ночь за тобой
            [00:11.00]идёт по снежным склонам
            [00:15.00]K, чтобы остановить
            [00:18.50]свои песни клади в папку lyrics
            """;

    private static String current;
    private static String last = "demo";
    private static List<Lrc.Line> lines = List.of();
    private static long started;
    private static boolean audio, loading;
    private static int session;
    private static boolean playKeyDown, nextKeyDown;

    public static Path folder() {
        return FabricLoader.getInstance().getConfigDir().resolve("aurora").resolve("lyrics");
    }

    public static void init() {
        try {
            Files.createDirectories(folder());
            Path demo = folder().resolve("demo.lrc");
            if (!Files.exists(demo)) Files.writeString(demo, DEMO);
        } catch (IOException ex) {
            System.err.println("[Aurora] lyrics folder: " + ex);
        }
    }

    /** Every song there is a text or a sound file for. */
    public static List<String> songs() {
        try (Stream<Path> files = Files.list(folder())) {
            return files.map(p -> p.getFileName().toString())
                    .filter(n -> n.toLowerCase(java.util.Locale.ROOT).matches(".+\\.(lrc|mp3|ogg)"))
                    .map(n -> n.substring(0, n.length() - 4)).distinct().sorted().toList();
        } catch (IOException ex) {
            return List.of();
        }
    }

    /** The sound file of a song, or null. */
    private static Path sound(String song) {
        try (Stream<Path> files = Files.list(folder())) {
            return files.filter(p -> {
                String n = p.getFileName().toString();
                return n.length() == song.length() + 4 && n.startsWith(song)
                        && n.toLowerCase(java.util.Locale.ROOT).matches(".+\\.(mp3|ogg)");
            }).findFirst().orElse(null);
        } catch (IOException ex) {
            return null;
        }
    }

    public static boolean hasAudio(String song) {
        return sound(song) != null;
    }

    public static boolean hasText(String song) {
        return Files.exists(folder().resolve(song + ".lrc"));
    }

    /** Songs already asked for, so each is looked up once. */
    private static final java.util.Set<String> SEARCHED = new java.util.HashSet<>();

    public static boolean searching(String song) {
        return SEARCHING.contains(song);
    }

    private static final java.util.Set<String> SEARCHING = new java.util.HashSet<>();

    /** Downloads the texts of all sound files that have none. */
    public static void fetchMissing() {
        for (String song : songs()) {
            if (!hasText(song) && !SEARCHED.contains(song)) download(song, false);
        }
    }

    /** Looks a typed title up, saves the text and starts it. */
    public static void search(String title) {
        String song = Fetch.fileName(title);
        if (song.isEmpty()) return;
        if (hasText(song)) play(song);
        else download(song, true);
    }

    private static void download(String song, boolean thenPlay) {
        SEARCHED.add(song);
        if (!SEARCHING.add(song)) return;
        if (thenPlay) Notifications.info(song, "ищу текст…");
        Thread thread = new Thread(() -> {
            String found = null;
            boolean failed = false;
            try {
                found = Fetch.find(song);
                if (found != null) Files.writeString(folder().resolve(song + ".lrc"), found, StandardCharsets.UTF_8);
            } catch (IOException | RuntimeException ex) {
                failed = true;
                System.err.println("[Aurora] lyrics search failed: " + ex);
            } catch (InterruptedException ex) {
                failed = true;
            }
            boolean ok = found != null && !failed, error = failed;
            MinecraftClient.getInstance().execute(() -> {
                SEARCHING.remove(song);
                if (ok) {
                    if (thenPlay) play(song);
                    else Notifications.info(song, "текст найден");
                    return;
                }
                // A network error may be tried again.
                if (error) SEARCHED.remove(song);
                Notifications.info(song, error ? "нет связи с lrclib" : "текст не найден");
            });
        }, "aurora-lyrics");
        thread.setDaemon(true);
        thread.start();
    }

    /** The song being played, or null. */
    public static String current() {
        return current;
    }

    public static List<Lrc.Line> lines() {
        return lines;
    }

    public static void play(String song) {
        stop();
        if (!hasText(song)) {
            last = song;
            download(song, true);
            return;
        }
        try {
            lines = Lrc.parse(Files.readAllLines(folder().resolve(song + ".lrc"), StandardCharsets.UTF_8));
        } catch (IOException ex) {
            Notifications.info("World Lyrics", "не читается файл, нужен UTF-8");
            return;
        }
        if (lines.isEmpty()) {
            Notifications.info("World Lyrics", "в файле нет меток времени");
            return;
        }
        Modules.LYRICS.enabled = true;
        current = last = song;
        started = System.currentTimeMillis();
        Path file = sound(song);
        if (file == null) {
            Notifications.info(song, "только текст");
            return;
        }
        loading = true;
        int mine = session;
        Thread thread = new Thread(() -> {
            Audio.Pcm pcm = null;
            try {
                pcm = Audio.decode(file);
            } catch (IOException | RuntimeException | OutOfMemoryError ex) {
                System.err.println("[Aurora] cannot decode " + song + ": " + ex);
            }
            Audio.Pcm decoded = pcm;
            MinecraftClient.getInstance().execute(() -> {
                if (mine != session) {
                    if (decoded != null) decoded.free();
                    return;
                }
                loading = false;
                started = System.currentTimeMillis();
                if (decoded == null) {
                    Notifications.info(song, "звук не читается");
                    return;
                }
                audio = Audio.play(decoded, Modules.LYRICS.volume.value / 100f);
                decoded.free();
                Notifications.info(song, audio ? "играет" : "нет звука, только текст");
            });
        }, "aurora-ogg");
        thread.setDaemon(true);
        thread.start();
    }

    public static void stop() {
        session++;
        Audio.stop();
        current = null;
        lines = List.of();
        audio = loading = false;
    }

    /** Seconds into the song, including the user's shift. */
    public static float time() {
        if (current == null || loading) return -1;
        float t = audio ? Audio.position() : (System.currentTimeMillis() - started) / 1000f;
        return t + Modules.LYRICS.offset.value;
    }

    /** Index of the line being sung, or -1. */
    public static int index() {
        float t = time();
        int i = -1;
        while (i + 1 < lines.size() && lines.get(i + 1).time() <= t) i++;
        return i;
    }

    /** How long a line lasts, for the word-by-word reveal. */
    public static float duration(int i) {
        float next = i + 1 < lines.size() ? lines.get(i + 1).time() : lines.get(i).time() + 5;
        return Math.max(0.6f, Math.min(8, next - lines.get(i).time()));
    }

    /** The line to show right now, or null between songs and in long gaps. */
    public static String line() {
        int i = index();
        if (i < 0 || lines.get(i).text().isEmpty() || time() - lines.get(i).time() > 9) return null;
        return lines.get(i).text();
    }

    public static void tick(MinecraftClient mc) {
        boolean free = mc.currentScreen == null && mc.player != null;
        boolean play = Input.key(GLFW.GLFW_KEY_K), next = Input.key(GLFW.GLFW_KEY_J);
        if (free && play && !playKeyDown) {
            if (current != null) stop();
            else if (songs().contains(last)) play(last);
            else if (!songs().isEmpty()) play(songs().get(0));
        }
        if (free && next && !nextKeyDown) {
            List<String> all = new ArrayList<>(songs());
            if (!all.isEmpty()) play(all.get((all.indexOf(last) + 1) % all.size()));
        }
        playKeyDown = play;
        nextKeyDown = next;
        if (current == null || loading) return;
        Audio.volume(Modules.LYRICS.volume.value / 100f);
        float end = lines.get(lines.size() - 1).time() + 6;
        if (!Modules.LYRICS.enabled || (audio ? !Audio.playing() : time() > end)) stop();
    }
}
