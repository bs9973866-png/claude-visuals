package dev.cinder.pvp;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;

/** Friends, waypoints and command binds, saved apart from module settings. */
public final class Data {
    public static final class Point {
        public String name, world;
        public int x, y, z;

        public Point(String name, String world, int x, int y, int z) {
            this.name = name;
            this.world = world;
            this.x = x;
            this.y = y;
            this.z = z;
        }
    }

    public Set<String> friends = new LinkedHashSet<>();
    public List<Point> points = new ArrayList<>();
    /** Key name (for example "g" or "f6") to chat command without the slash. */
    public Map<String, String> commands = new LinkedHashMap<>();

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Data instance;

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("cinder-data.json");
    }

    public static Data get() {
        if (instance == null) {
            try {
                Path source = Files.exists(path()) ? path() : dev.cinder.Config.old(path());
                if (Files.exists(source)) instance = GSON.fromJson(Files.readString(source), Data.class);
            } catch (IOException | RuntimeException e) {
                System.err.println("[Cinder] data load failed: " + e);
            }
            if (instance == null) instance = new Data();
        }
        return instance;
    }

    public static void save() {
        try {
            Files.writeString(path(), GSON.toJson(get()));
        } catch (IOException e) {
            System.err.println("[Cinder] data save failed: " + e);
        }
    }

    public static boolean isFriend(String name) {
        for (String f : get().friends) {
            if (f.equalsIgnoreCase(name)) return true;
        }
        return false;
    }
}
