package dev.aurora.lyrics;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Locale;

/** Finds timed lyrics for a song title in the free LRCLIB database. */
public final class Fetch {
    private Fetch() {}

    /** A file or song title turned into search words: no extension, brackets or site names. */
    public static String clean(String name) {
        return name.replace('_', ' ')
                .replaceAll("(?i)\\.(mp3|ogg|lrc)$", "")
                .replaceAll("\\([^)]*\\)|\\[[^\\]]*]|\\{[^}]*}", " ")
                .replaceAll("(?i)\\S+\\.(net|com|ru|org|me|cc)\\b", " ")
                .replaceAll("(?i)\\b(official|lyrics|audio|video|320 ?kbps|128 ?kbps)\\b", " ")
                .replaceAll("[-–—|]+", " ")
                .replaceAll("\\s+", " ")
                .strip();
    }

    /** A typed title made safe to use as a file name. */
    static String fileName(String name) {
        String safe = name.replaceAll("[\\\\/:*?\"<>|\\p{Cntrl}]", " ").replaceAll("\\s+", " ").strip();
        safe = safe.replaceAll("^\\.+", "");
        return safe.length() > 80 ? safe.substring(0, 80).strip() : safe;
    }

    /** The .lrc text of the best match, or null if the database has none. Blocks; call off the render thread. */
    public static String find(String title) throws IOException, InterruptedException {
        String query = clean(title);
        if (query.isEmpty()) return null;
        String url = "https://lrclib.net/api/search?q="
                + URLEncoder.encode(query.toLowerCase(Locale.ROOT), StandardCharsets.UTF_8);
        HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10))
                .followRedirects(HttpClient.Redirect.NORMAL).build();
        HttpRequest request = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(20))
                .header("User-Agent", "Aurora/2.1.0 (https://github.com/bs9973866-png/claude-visuals)")
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) throw new IOException("HTTP " + response.statusCode());
        JsonArray results = JsonParser.parseString(response.body()).getAsJsonArray();
        for (JsonElement element : results) {
            JsonObject song = element.getAsJsonObject();
            JsonElement synced = song.get("syncedLyrics");
            if (synced != null && !synced.isJsonNull() && !synced.getAsString().isBlank()) return synced.getAsString();
        }
        return null;
    }
}
