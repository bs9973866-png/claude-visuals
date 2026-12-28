package dev.claude.visuals.world;

import dev.claude.visuals.module.Modules;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.Heightmap;
import net.minecraft.world.LightType;
import org.joml.Vector3f;

/**
 * Smooth snow mounds on top of blocks under open sky. Purely visual.
 * Meshes are cached per chunk and stay while the chunk is within range, even
 * if the game has unloaded it. Far chunks use less detail.
 */
final class Drifts {
    /** Floats per vertex: x, y, z (relative to the chunk), shade, alpha, sky light, block light. */
    private static final int STRIDE = 7;
    private static final int BUILDS_PER_FRAME = 3;
    private static final long REFRESH_MS = 4000;

    private static final class Mesh {
        float[] data;
        int lod;
        float depth;
        long builtAt;
    }

    private static final Map<Long, Mesh> CACHE = new HashMap<>();

    private Drifts() {}

    static void clear() {
        CACHE.clear();
    }

    private static long key(int cx, int cz) {
        return ((long) cx << 32) | (cz & 0xFFFFFFFFL);
    }

    private static int lodFor(int ring) {
        return ring <= 1 ? 0 : ring <= 4 ? 1 : 2;
    }

    static void render(Shapes s, ClientWorld world, float day) {
        MinecraftClient mc = MinecraftClient.getInstance();
        int range = Math.min((int) Modules.ATMOSPHERE.range.value, mc.options.getViewDistance().getValue());
        if (Modules.FPS_BOOST.light()) range = Math.min(range, 5);
        float depth = Modules.ATMOSPHERE.depth.value / 100f;
        int px = (int) Math.floor(s.camX) >> 4, pz = (int) Math.floor(s.camZ) >> 4;
        long now = System.currentTimeMillis();

        int keep = range + 2;
        CACHE.keySet().removeIf(k -> Math.abs((int) (k >> 32) - px) > keep
                || Math.abs(k.intValue() - pz) > keep);

        // Nearest chunks first.
        int budget = BUILDS_PER_FRAME;
        for (int ring = 0; ring <= range && budget > 0; ring++) {
            for (int dx = -ring; dx <= ring && budget > 0; dx++) {
                for (int dz = -ring; dz <= ring && budget > 0; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != ring) continue;
                    int cx = px + dx, cz = pz + dz, lod = lodFor(ring);
                    Mesh mesh = CACHE.get(key(cx, cz));
                    boolean stale = mesh == null || mesh.lod != lod || mesh.depth != depth
                            || (ring <= 1 && now - mesh.builtAt > REFRESH_MS);
                    if (!stale || !world.getChunkManager().isChunkLoaded(cx, cz)) continue;
                    mesh = new Mesh();
                    mesh.lod = lod;
                    mesh.depth = depth;
                    mesh.builtAt = now;
                    mesh.data = build(world, cx, cz, lod, depth);
                    CACHE.put(key(cx, cz), mesh);
                    budget--;
                }
            }
        }

        Vector3f forward = mc.gameRenderer.getCamera().getRotation().transform(new Vector3f(0, 0, -1));
        double flat = Math.hypot(forward.x, forward.z);
        float edge = range * 16;
        for (Map.Entry<Long, Mesh> entry : CACHE.entrySet()) {
            int cx = (int) (entry.getKey() >> 32), cz = entry.getKey().intValue();
            double ox = cx * 16.0, oz = cz * 16.0;
            double rx = ox + 8 - s.camX, rz = oz + 8 - s.camZ;
            double dist = Math.sqrt(rx * rx + rz * rz);
            // Skip chunks behind the camera (unless looking steeply up or down).
            if (dist > 32 && flat > 0.7 && (rx * forward.x + rz * forward.z) / flat + 14 < 0.3 * dist) continue;
            // Fade out towards the edge of the range.
            float fade = (float) Math.max(0, Math.min(1, (edge + 8 - dist) / 24));
            if (fade <= 0) continue;
            // Lift far meshes a little to avoid z-fighting with the ground.
            double lift = Math.min(0.08, dist * 0.0006);
            float[] d = entry.getValue().data;
            for (int i = 0; i < d.length; i += STRIDE) {
                float light = Math.max(0.22f, Math.max(d[i + 6], d[i + 5] * day));
                float v = d[i + 3] * light;
                int r = (int) (v * 244), g = (int) (v * 248), b = (int) (Math.min(1f, v * 1.04f) * 255);
                s.vertex(ox + d[i], d[i + 1] + lift, oz + d[i + 2],
                        Shapes.alpha((r << 16) | (g << 8) | b, d[i + 4] * fade));
            }
        }
    }

    private static float[] build(ClientWorld world, int chunkX, int chunkZ, int lod, float depth) {
        int size = 18; // the chunk plus a one-block border
        int[][] top = new int[size][size];
        boolean[][] solid = new boolean[size][size];
        BlockPos.Mutable pos = new BlockPos.Mutable();
        int baseX = chunkX << 4, baseZ = chunkZ << 4;
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                int x = baseX - 1 + i, z = baseZ - 1 + j;
                top[i][j] = world.getTopY(Heightmap.Type.MOTION_BLOCKING, x, z);
                pos.set(x, top[i][j] - 1, z);
                solid[i][j] = world.getBlockState(pos).isSideSolidFullSquare(world, pos, Direction.UP);
            }
        }

        FloatList out = new FloatList();
        // Near: 3x3 quads per block. Middle: one per block. Far: one per 2x2 blocks.
        int cell = lod == 2 ? 2 : 1;
        int steps = lod == 0 ? 3 : 1;
        int[][] corners = {{0, 0}, {0, 1}, {1, 1}, {1, 0}};
        for (int bx = 0; bx < 16; bx += cell) {
            for (int bz = 0; bz < 16; bz += cell) {
                int i = bx + 1, j = bz + 1, y = top[i][j];
                boolean ok = true;
                for (int a = 0; a < cell; a++) {
                    for (int b = 0; b < cell; b++) ok &= solid[i + a][j + b] && top[i + a][j + b] == y;
                }
                if (!ok) continue;

                // A corner flattens where a neighbouring column has another height.
                float[][] edge = new float[2][2];
                for (int ex = 0; ex < 2; ex++) {
                    for (int ez = 0; ez < 2; ez++) {
                        boolean same = true;
                        for (int a = -1; a <= 0; a++) {
                            for (int b = -1; b <= 0; b++) {
                                int ni = i + ex * cell + a, nj = j + ez * cell + b;
                                same &= solid[ni][nj] && top[ni][nj] == y;
                            }
                        }
                        edge[ex][ez] = same ? 1 : 0.15f;
                    }
                }
                pos.set(baseX + bx, y, baseZ + bz);
                float sky = world.getLightLevel(LightType.SKY, pos) / 15f;
                float block = world.getLightLevel(LightType.BLOCK, pos) / 15f;

                for (int u = 0; u < steps; u++) {
                    for (int v = 0; v < steps; v++) {
                        float[] quad = new float[4 * STRIDE];
                        float max = 0;
                        for (int c = 0; c < 4; c++) {
                            float fx = (u + corners[c][0]) / (float) steps, fz = (v + corners[c][1]) / (float) steps;
                            float e = lerp(lerp(edge[0][0], edge[1][0], fx), lerp(edge[0][1], edge[1][1], fx), fz);
                            float lx = bx + fx * cell, lz = bz + fz * cell;
                            double wx = baseX + lx, wz = baseZ + lz;
                            float h = height(wx, wz) * e * depth;
                            float slope = height(wx + 0.35, wz + 0.2) - height(wx, wz);
                            int o = c * STRIDE;
                            quad[o] = lx;
                            quad[o + 1] = y + 0.012f + h;
                            quad[o + 2] = lz;
                            quad[o + 3] = Math.max(0.7f, Math.min(1f, 0.9f - slope * 1.2f + h * 0.25f));
                            quad[o + 4] = Math.min(1f, h * 14);
                            quad[o + 5] = sky;
                            quad[o + 6] = block;
                            max = Math.max(max, h);
                        }
                        if (max > 0.004f) out.add(quad);
                    }
                }
            }
        }
        return out.toArray();
    }

    private static final class FloatList {
        private float[] data = new float[1024];
        private int size;

        void add(float[] values) {
            if (size + values.length > data.length) data = java.util.Arrays.copyOf(data, (size + values.length) * 2);
            System.arraycopy(values, 0, data, size, values.length);
            size += values.length;
        }

        float[] toArray() {
            return java.util.Arrays.copyOf(data, size);
        }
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
