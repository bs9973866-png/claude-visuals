package dev.claude.visuals;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.claude.visuals.module.HudElement;
import dev.claude.visuals.module.Module;
import dev.claude.visuals.module.Modules;
import dev.claude.visuals.module.Setting;
import dev.claude.visuals.module.Theme;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.loader.api.FabricLoader;

public final class Config {
    private Config() {}

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static final class Entry {
        Boolean enabled;
        Float x, y;
        Map<String, Float> settings = new HashMap<>();
    }

    private static final class Data {
        Map<String, Entry> modules = new HashMap<>();
        Map<String, Float> theme = new HashMap<>();
    }

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("claudevisuals.json");
    }

    public static void load() {
        try {
            if (!Files.exists(path())) return;
            Data data = GSON.fromJson(Files.readString(path()), Data.class);
            if (data == null) return;
            for (Module m : Modules.ALL) {
                Entry e = data.modules.get(m.id);
                if (e == null) continue;
                if (e.enabled != null) m.enabled = e.enabled;
                if (m instanceof HudElement h && e.x != null && e.y != null) {
                    h.fx = e.x;
                    h.fy = e.y;
                }
                for (Setting s : m.settings) {
                    Float v = e.settings.get(s.id);
                    if (v != null) s.set(v);
                }
            }
            for (Setting s : Theme.SETTINGS) {
                Float v = data.theme.get(s.id);
                if (v != null) s.set(v);
            }
        } catch (IOException | RuntimeException ex) {
            System.err.println("[ClaudeVisuals] config load failed: " + ex);
        }
    }

    public static void save() {
        Data data = new Data();
        for (Module m : Modules.ALL) {
            Entry e = new Entry();
            e.enabled = m.enabled;
            if (m instanceof HudElement h) {
                e.x = h.fx;
                e.y = h.fy;
            }
            for (Setting s : m.settings) e.settings.put(s.id, s.value);
            data.modules.put(m.id, e);
        }
        for (Setting s : Theme.SETTINGS) data.theme.put(s.id, s.value);
        try {
            Files.writeString(path(), GSON.toJson(data));
        } catch (IOException ex) {
            System.err.println("[ClaudeVisuals] config save failed: " + ex);
        }
    }
}
