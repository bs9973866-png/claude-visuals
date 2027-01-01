package dev.aurora;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.aurora.module.HudElement;
import dev.aurora.module.Module;
import dev.aurora.module.Modules;
import dev.aurora.module.Setting;
import dev.aurora.module.Theme;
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
        Integer key;
        Float x, y;
        Map<String, Float> settings = new HashMap<>();
    }

    private static final class Data {
        Map<String, Entry> modules = new HashMap<>();
        Map<String, Float> theme = new HashMap<>();
    }

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("aurora.json");
    }

    private static Path preset(int slot) {
        return FabricLoader.getInstance().getConfigDir().resolve("aurora-preset" + slot + ".json");
    }

    /** The file as written under one of the mod's older names, so settings survive a rename. */
    public static Path old(Path file) {
        String name = file.getFileName().toString();
        Path aurora = file.resolveSibling(name.replace("aurora", "cinder"));
        return Files.exists(aurora) ? aurora : file.resolveSibling(name.replace("aurora", "claudevisuals"));
    }

    public static boolean hasPreset(int slot) {
        return Files.exists(preset(slot)) || Files.exists(old(preset(slot)));
    }

    public static void load() {
        read(path());
    }

    public static void loadPreset(int slot) {
        read(preset(slot));
    }

    public static void save() {
        write(path());
    }

    public static void savePreset(int slot) {
        write(preset(slot));
    }

    private static void read(Path file) {
        try {
            Path source = Files.exists(file) ? file : old(file);
            if (!Files.exists(source)) return;
            Data data = GSON.fromJson(Files.readString(source), Data.class);
            if (data == null) return;
            for (Module m : Modules.ALL) {
                Entry e = data.modules.get(m.id);
                if (e == null) continue;
                if (e.enabled != null) m.enabled = e.enabled;
                if (e.key != null) m.key = e.key;
                if (m instanceof HudElement h && e.x != null && e.y != null) {
                    h.fx = e.x;
                    h.fy = e.y;
                }
                for (Setting s : m.settings) {
                    Float v = e.settings.get(s.id);
                    // Restore values of FPS Boost belong to this computer, not to a preset.
                    if (v != null && (s.type != Setting.Type.HIDDEN || file.equals(path()))) s.set(v);
                }
            }
            for (Setting s : Theme.SETTINGS) {
                Float v = data.theme.get(s.id);
                if (v != null) s.set(v);
            }
        } catch (IOException | RuntimeException ex) {
            System.err.println("[Aurora] config load failed: " + ex);
        }
    }

    private static void write(Path file) {
        Data data = new Data();
        for (Module m : Modules.ALL) {
            Entry e = new Entry();
            e.enabled = m.enabled;
            e.key = m.key;
            if (m instanceof HudElement h) {
                e.x = h.fx;
                e.y = h.fy;
            }
            for (Setting s : m.settings) e.settings.put(s.id, s.value);
            data.modules.put(m.id, e);
        }
        for (Setting s : Theme.SETTINGS) data.theme.put(s.id, s.value);
        try {
            Files.writeString(file, GSON.toJson(data));
        } catch (IOException ex) {
            System.err.println("[Aurora] config save failed: " + ex);
        }
    }
}
