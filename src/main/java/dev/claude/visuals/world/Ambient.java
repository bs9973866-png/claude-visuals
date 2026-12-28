package dev.claude.visuals.world;

import dev.claude.visuals.module.Modules;
import dev.claude.visuals.module.Theme;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;

/** Trail behind the player, fireflies and falling petals. */
final class Ambient {
    private static final Random RANDOM = new Random();
    private static final List<double[]> FLIES = new ArrayList<>(); // x, y, z, phase
    private static final List<double[]> PETALS = new ArrayList<>(); // x, y, z, phase
    private static final ArrayDeque<double[]> TRAIL = new ArrayDeque<>(); // x, y, z, time

    private Ambient() {}

    static void clear() {
        FLIES.clear();
        PETALS.clear();
        TRAIL.clear();
    }

    static void render(Shapes s, ClientWorld world, float dt, float tickProgress) {
        double time = (System.currentTimeMillis() % 1_000_000) / 1000.0;
        if (Modules.TRAILS.enabled) trail(s, tickProgress);
        else TRAIL.clear();
        if (Modules.FIREFLIES.enabled) fireflies(s, world, dt, time);
        else FLIES.clear();
        if (Modules.PETALS.enabled) petals(s, world, dt, time);
        else PETALS.clear();
    }

    private static int ground(ClientWorld world, double x, double z) {
        return world.getTopY(Heightmap.Type.MOTION_BLOCKING, (int) Math.floor(x), (int) Math.floor(z));
    }

    private static void trail(Shapes s, float tickProgress) {
        MinecraftClient mc = MinecraftClient.getInstance();
        Vec3d p = mc.player.getLerpedPos(tickProgress);
        long now = System.currentTimeMillis();
        double[] last = TRAIL.peekLast();
        if (last == null || Math.hypot(p.x - last[0], p.z - last[2]) > 0.12 || Math.abs(p.y + 0.15 - last[1]) > 0.12) {
            if (last != null && Math.hypot(p.x - last[0], p.z - last[2]) > 8) TRAIL.clear(); // teleport
            TRAIL.add(new double[] {p.x, p.y + 0.15, p.z, now});
        }
        while (!TRAIL.isEmpty() && now - TRAIL.peek()[3] > 1200) TRAIL.poll();
        double[] prev = null;
        for (double[] point : TRAIL) {
            if (prev != null) {
                float a = 1 - (now - (long) prev[3]) / 1200f, b = 1 - (now - (long) point[3]) / 1200f;
                int accent = Theme.accent();
                s.vertex(prev[0], prev[1], prev[2], Shapes.alpha(accent, a * 0.7f));
                s.vertex(point[0], point[1], point[2], Shapes.alpha(accent, b * 0.7f));
                s.vertex(point[0], point[1] + 0.55, point[2], Shapes.alpha(accent, 0));
                s.vertex(prev[0], prev[1] + 0.55, prev[2], Shapes.alpha(accent, 0));
                s.streak(prev[0], prev[1], prev[2], point[0], point[1], point[2], 0.04f,
                        Shapes.alpha(accent, a), Shapes.alpha(accent, b));
            }
            prev = point;
        }
    }

    private static void fireflies(Shapes s, ClientWorld world, float dt, double time) {
        int count = (int) Modules.FIREFLIES.amount.value;
        while (FLIES.size() > count) FLIES.remove(FLIES.size() - 1);
        for (int tries = 0; FLIES.size() < count && tries < 40; tries++) {
            double x = s.camX + RANDOM.nextDouble() * 24 - 12, z = s.camZ + RANDOM.nextDouble() * 24 - 12;
            int floor = ground(world, x, z);
            if (Math.abs(floor - s.camY) > 12) continue;
            FLIES.add(new double[] {x, floor + 0.3 + RANDOM.nextDouble() * 2.2, z, RANDOM.nextDouble() * 6.28});
        }
        for (Iterator<double[]> it = FLIES.iterator(); it.hasNext();) {
            double[] f = it.next();
            f[0] += Math.sin(time * 0.9 + f[3]) * 0.4 * dt;
            f[1] += Math.sin(time * 1.7 + f[3] * 2) * 0.25 * dt;
            f[2] += Math.cos(time * 0.7 + f[3]) * 0.4 * dt;
            if (Math.hypot(f[0] - s.camX, f[2] - s.camZ) > 16 || f[1] < ground(world, f[0], f[2])) {
                it.remove();
                continue;
            }
            float blink = (float) (0.55 + 0.45 * Math.sin(time * 2.5 + f[3] * 5));
            s.glow(f[0], f[1], f[2], 0.13f, Shapes.alpha(0xD8FF7A, 0.35f * blink));
            s.glow(f[0], f[1], f[2], 0.035f, Shapes.alpha(0xFFFFD0, blink));
        }
    }

    private static void petals(Shapes s, ClientWorld world, float dt, double time) {
        int count = (int) Modules.PETALS.amount.value;
        while (PETALS.size() > count) PETALS.remove(PETALS.size() - 1);
        while (PETALS.size() < count) {
            PETALS.add(new double[] {s.camX + RANDOM.nextDouble() * 28 - 14, s.camY - 3 + RANDOM.nextDouble() * 12,
                    s.camZ + RANDOM.nextDouble() * 28 - 14, RANDOM.nextDouble() * 6.28});
        }
        for (double[] p : PETALS) {
            p[0] += (0.5 + Math.sin(time * 1.4 + p[3]) * 0.6) * dt;
            p[1] -= 0.7 * dt;
            p[2] += Math.cos(time + p[3]) * 0.5 * dt;
            int floor = ground(world, p[0], p[2]);
            if (p[1] < floor || Math.abs(p[0] - s.camX) > 14 || Math.abs(p[2] - s.camZ) > 14) {
                p[0] = s.camX + RANDOM.nextDouble() * 28 - 14;
                p[1] = s.camY + 4 + RANDOM.nextDouble() * 6;
                p[2] = s.camZ + RANDOM.nextDouble() * 28 - 14;
                continue;
            }
            // A tumbling leaf: a diamond whose width follows its spin.
            double spin = time * 2 + p[3], size = 0.085;
            double ax = Math.cos(spin) * size, ay = Math.sin(spin) * size;
            double wide = size * 0.6 * Math.abs(Math.cos(time * 3 + p[3]));
            double bx = -Math.sin(spin) * wide, by = Math.cos(spin) * wide;
            int color = Shapes.alpha(0xFFB3C8, 0.95f), tip = Shapes.alpha(0xFF7FA6, 0.95f);
            leaf(s, p, ax, ay, color);
            leaf(s, p, bx, by, color);
            leaf(s, p, -ax, -ay, tip);
            leaf(s, p, -bx, -by, color);
        }
    }

    private static void leaf(Shapes s, double[] p, double x, double y, int color) {
        s.vertex(p[0] + s.right.x * x + s.up.x * y, p[1] + s.right.y * x + s.up.y * y,
                p[2] + s.right.z * x + s.up.z * y, color);
    }
}
