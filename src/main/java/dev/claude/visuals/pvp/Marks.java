package dev.claude.visuals.pvp;

import dev.claude.visuals.module.Modules;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.MinecraftClient;

/** Waypoints and the death point for the current server and dimension. */
public final class Marks {
    private Marks() {}

    public static Data.Point death;
    private static long diedAt;

    public static String world(MinecraftClient mc) {
        String server = mc.getCurrentServerEntry() != null ? mc.getCurrentServerEntry().address
                : mc.getServer() != null ? "local:" + mc.getServer().getSaveProperties().getLevelName() : "?";
        return server + "|" + (mc.world == null ? "" : mc.world.getRegistryKey().getValue());
    }

    static void died(MinecraftClient mc) {
        death = new Data.Point("Смерть", world(mc), mc.player.getBlockX(), mc.player.getBlockY(), mc.player.getBlockZ());
        diedAt = System.currentTimeMillis();
    }

    public static List<Data.Point> visible(MinecraftClient mc) {
        List<Data.Point> out = new ArrayList<>();
        if (mc.world == null) return out;
        String here = world(mc);
        if (Modules.WAYPOINTS.enabled) {
            for (Data.Point p : Data.get().points) {
                if (p.world.equals(here)) out.add(p);
            }
        }
        if (Modules.DEATH_POINT.enabled && death != null && death.world.equals(here)) out.add(death);
        return out;
    }

    /** Removes the death point once we walk back to it. */
    public static void tick(MinecraftClient mc) {
        if (death == null || mc.player == null || mc.player.isDead() || System.currentTimeMillis() - diedAt < 5000
                || !death.world.equals(world(mc))) return;
        if (mc.player.squaredDistanceTo(death.x + 0.5, death.y, death.z + 0.5) < 16) death = null;
    }
}
