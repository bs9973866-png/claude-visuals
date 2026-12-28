package dev.claude.visuals.world;

import dev.claude.visuals.module.AtmosphereModule;
import dev.claude.visuals.module.Modules;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.world.Heightmap;

/** Our own snowflakes and rain drops. Nothing falls under a roof. */
final class Weather {
    private static final float RANGE = 18;
    private static final Random RANDOM = new Random();
    private static final List<Drop> DROPS = new ArrayList<>();
    private static final List<double[]> SPLASHES = new ArrayList<>(); // x, y, z, age

    private static final class Drop {
        double x, y, z;
        float phase, size;
        boolean live;
        /** Ground height of the column the drop was last in. */
        int column = Integer.MIN_VALUE, row, floor;

        int floor(ClientWorld world) {
            int bx = (int) Math.floor(x), bz = (int) Math.floor(z);
            if (bx != column || bz != row) {
                column = bx;
                row = bz;
                floor = world.getTopY(Heightmap.Type.MOTION_BLOCKING, bx, bz);
            }
            return floor;
        }
    }

    private Weather() {}

    private static void spawn(Drop d, ClientWorld world, double cx, double cy, double cz, boolean anywhere) {
        d.x = cx + (RANDOM.nextFloat() * 2 - 1) * RANGE;
        d.z = cz + (RANDOM.nextFloat() * 2 - 1) * RANGE;
        d.y = anywhere ? cy - 4 + RANDOM.nextFloat() * 18 : cy + 6 + RANDOM.nextFloat() * 8;
        d.phase = RANDOM.nextFloat() * 6.28f;
        d.size = 0.6f + RANDOM.nextFloat() * 0.8f;
        d.column = Integer.MIN_VALUE;
        d.live = d.y > d.floor(world);
    }

    static void clear() {
        DROPS.clear();
        SPLASHES.clear();
    }

    static void render(Shapes s, ClientWorld world, float dt, float light) {
        AtmosphereModule m = Modules.ATMOSPHERE;
        boolean rain = (int) m.weather.value == 1;
        int count = (int) m.amount.value;
        if (Modules.FPS_BOOST.light()) count /= 3;
        while (DROPS.size() > count) DROPS.remove(DROPS.size() - 1);
        while (DROPS.size() < count) {
            Drop d = new Drop();
            spawn(d, world, s.camX, s.camY, s.camZ, true);
            DROPS.add(d);
        }

        float fall = (rain ? 16f : 1.3f) * m.fall.value / 100f;
        float wind = m.wind.value / 100f * (rain ? 3f : 0.9f);
        float size = m.size.value / 100f;
        float time = (System.currentTimeMillis() % 1_000_000) / 1000f;
        int shade = (int) (light * 255);
        int color = rain ? ((shade * 7 / 10) << 16) | ((shade * 8 / 10) << 8) | shade : (shade << 16) | (shade << 8) | shade;

        for (Drop d : DROPS) {
            d.y -= fall * d.size * dt;
            d.x += (wind + (rain ? 0 : Math.sin(time * 1.3 + d.phase) * 0.35)) * dt;
            d.z += (wind * 0.4 + (rain ? 0 : Math.cos(time + d.phase) * 0.35)) * dt;
            double dx = d.x - s.camX, dz = d.z - s.camZ;
            if (Math.abs(dx) > RANGE || Math.abs(dz) > RANGE || d.y < s.camY - 14) {
                spawn(d, world, s.camX, s.camY, s.camZ, Math.abs(dx) > RANGE || Math.abs(dz) > RANGE);
                continue;
            }
            int floor = d.floor(world);
            if (d.y <= floor) {
                if (rain && d.live && SPLASHES.size() < 120 && RANDOM.nextInt(3) == 0) {
                    SPLASHES.add(new double[] {d.x, floor + 0.02, d.z, 0});
                }
                spawn(d, world, s.camX, s.camY, s.camZ, false);
                continue;
            }
            if (!d.live) continue;

            double dist = Math.sqrt(dx * dx + dz * dz);
            float fade = (float) Math.max(0, Math.min(1, (RANGE - dist) / 6));
            double near = dx * dx + dz * dz + (d.y - s.camY) * (d.y - s.camY);
            if (near < 0.8) continue;

            if (rain) {
                double len = 0.55 * d.size * size;
                double lean = wind * len / Math.max(1, fall);
                s.streak(d.x, d.y, d.z, d.x - lean, d.y + len, d.z - lean * 0.4, 0.018f * size,
                        Shapes.alpha(color, 0.65f * fade), Shapes.alpha(color, 0));
            } else if (near < 49 && d.size > 1.0f) {
                flake(s, d, 0.12f * d.size * size, time * 0.6f + d.phase, Shapes.alpha(color, 0.95f * fade));
            } else if (near < 100) {
                s.glow(d.x, d.y, d.z, 0.065f * d.size * size, Shapes.alpha(color, 0.95f * fade));
            } else {
                s.dot(d.x, d.y, d.z, 0.045f * d.size * size, Shapes.alpha(color, 0.85f * fade));
            }
        }

        for (Iterator<double[]> it = SPLASHES.iterator(); it.hasNext();) {
            double[] p = it.next();
            p[3] += dt;
            float t = (float) (p[3] / 0.35);
            if (t >= 1) {
                it.remove();
                continue;
            }
            s.ring(p[0], p[1], p[2], 0.05f + 0.16f * t, 0.035f, Shapes.alpha(color, 0.7f * (1 - t)));
        }
    }

    /** A six-armed snowflake with little side branches. */
    private static void flake(Shapes s, Drop d, float radius, float spin, int color) {
        s.glow(d.x, d.y, d.z, radius * 0.45f, color);
        for (int i = 0; i < 6; i++) {
            double a = spin + i * Math.PI / 3;
            double[] tip = point(s, d, a, radius);
            s.streak(d.x, d.y, d.z, tip[0], tip[1], tip[2], radius * 0.14f, color, color);
            double[] mid = point(s, d, a, radius * 0.55f);
            for (int side = -1; side <= 1; side += 2) {
                double[] end = point(s, d, a + side * 0.42, radius * 0.82f);
                s.streak(mid[0], mid[1], mid[2], end[0], end[1], end[2], radius * 0.09f, color, color);
            }
        }
    }

    private static double[] point(Shapes s, Drop d, double angle, float radius) {
        double cos = Math.cos(angle) * radius, sin = Math.sin(angle) * radius;
        return new double[] {d.x + s.right.x * cos + s.up.x * sin, d.y + s.right.y * cos + s.up.y * sin,
                d.z + s.right.z * cos + s.up.z * sin};
    }
}
