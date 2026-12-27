package dev.claude.visuals.world;

import dev.claude.visuals.module.Modules;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.Heightmap;
import net.minecraft.world.LightType;

/** Smooth snow mounds lying on top of blocks under open sky. Purely visual. */
final class Drifts {
    private static final int RADIUS = 11;
    private static final int STEPS = 3;

    private static final class Quad {
        final double[] x = new double[4], y = new double[4], z = new double[4];
        final float[] shade = new float[4];
        final float[] alpha = new float[4];
        float sky, block;
    }

    private static List<Quad> mesh = new ArrayList<>();
    private static long builtAt;
    private static int builtX = Integer.MIN_VALUE, builtZ;
    private static float builtDepth;

    private Drifts() {}

    static void clear() {
        mesh = new ArrayList<>();
        builtX = Integer.MIN_VALUE;
    }

    static void render(Shapes s, ClientWorld world, float day) {
        int px = (int) Math.floor(s.camX), pz = (int) Math.floor(s.camZ);
        float depth = Modules.ATMOSPHERE.depth.value / 100f;
        long now = System.currentTimeMillis();
        boolean moved = Math.abs(px - builtX) > 1 || Math.abs(pz - builtZ) > 1;
        if (moved || now - builtAt > 1000 || depth != builtDepth) {
            mesh = build(world, px, pz, depth);
            builtX = px;
            builtZ = pz;
            builtAt = now;
            builtDepth = depth;
        }
        for (Quad q : mesh) {
            float light = Math.max(0.22f, Math.max(q.block, q.sky * day));
            for (int i = 0; i < 4; i++) {
                float v = q.shade[i] * light;
                int r = (int) (v * 244), g = (int) (v * 248), b = (int) (Math.min(1f, v * 1.04f) * 255);
                s.vertex(q.x[i], q.y[i], q.z[i], Shapes.alpha((r << 16) | (g << 8) | b, q.alpha[i]));
            }
        }
    }

    private static List<Quad> build(ClientWorld world, int px, int pz, float depth) {
        int size = RADIUS * 2 + 3;
        int[][] top = new int[size][size];
        boolean[][] solid = new boolean[size][size];
        BlockPos.Mutable pos = new BlockPos.Mutable();
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                int x = px - RADIUS - 1 + i, z = pz - RADIUS - 1 + j;
                top[i][j] = world.getTopY(Heightmap.Type.MOTION_BLOCKING, x, z);
                pos.set(x, top[i][j] - 1, z);
                solid[i][j] = world.getBlockState(pos).isSideSolidFullSquare(world, pos, Direction.UP);
            }
        }
        List<Quad> out = new ArrayList<>();
        for (int i = 1; i < size - 1; i++) {
            for (int j = 1; j < size - 1; j++) {
                if (!solid[i][j]) continue;
                int x = px - RADIUS - 1 + i, z = pz - RADIUS - 1 + j, y = top[i][j];
                // A corner flattens to zero where a neighbouring column has another height.
                float[][] edge = new float[2][2];
                for (int cx = 0; cx < 2; cx++) {
                    for (int cz = 0; cz < 2; cz++) {
                        boolean same = true;
                        for (int a = -1; a <= 0; a++) {
                            for (int b = -1; b <= 0; b++) {
                                same &= solid[i + cx + a][j + cz + b] && top[i + cx + a][j + cz + b] == y;
                            }
                        }
                        edge[cx][cz] = same ? 1 : 0.15f;
                    }
                }
                pos.set(x, y, z);
                float sky = world.getLightLevel(LightType.SKY, pos) / 15f;
                float block = world.getLightLevel(LightType.BLOCK, pos) / 15f;
                for (int u = 0; u < STEPS; u++) {
                    for (int v = 0; v < STEPS; v++) {
                        Quad q = new Quad();
                        float max = 0;
                        int[][] corners = {{0, 0}, {0, 1}, {1, 1}, {1, 0}};
                        for (int c = 0; c < 4; c++) {
                            float fx = (u + corners[c][0]) / (float) STEPS, fz = (v + corners[c][1]) / (float) STEPS;
                            float e = lerp(lerp(edge[0][0], edge[1][0], fx), lerp(edge[0][1], edge[1][1], fx), fz);
                            float h = height(x + fx, z + fz) * e * depth;
                            float slope = height(x + fx + 0.35, z + fz + 0.2) - height(x + fx, z + fz);
                            q.x[c] = x + fx;
                            q.y[c] = y + 0.012 + h;
                            q.z[c] = z + fz;
                            q.shade[c] = Math.max(0.7f, Math.min(1f, 0.9f - slope * 1.2f + h * 0.25f));
                            q.alpha[c] = Math.min(1f, h * 14);
                            max = Math.max(max, h);
                        }
                        q.sky = sky;
                        q.block = block;
                        if (max > 0.004f) out.add(q);
                    }
                }
            }
        }
        return out;
    }

    private static float height(double x, double z) {
        float n = noise(x * 0.33, z * 0.33) * 0.75f + noise(x * 0.95 + 17, z * 0.95 + 5) * 0.25f;
        return Math.max(0, n - 0.36f) * 0.75f;
    }

    private static float noise(double x, double z) {
        int ix = (int) Math.floor(x), iz = (int) Math.floor(z);
        float fx = (float) (x - ix), fz = (float) (z - iz);
        fx = fx * fx * (3 - 2 * fx);
        fz = fz * fz * (3 - 2 * fz);
        return lerp(lerp(hash(ix, iz), hash(ix + 1, iz), fx), lerp(hash(ix, iz + 1), hash(ix + 1, iz + 1), fx), fz);
    }

    private static float hash(int x, int z) {
        int h = x * 374761393 + z * 668265263;
        h = (h ^ (h >>> 13)) * 1274126177;
        return ((h ^ (h >>> 16)) & 0xFFFF) / 65535f;
    }

    private static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }
}
