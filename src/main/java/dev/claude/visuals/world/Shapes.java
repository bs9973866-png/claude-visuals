package dev.claude.visuals.world;

import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Vector3f;

/** Smooth coloured geometry. All inputs are world coordinates. */
final class Shapes {
    static int count;
    private final VertexConsumer out;
    private final MatrixStack.Entry entry;
    final double camX, camY, camZ;
    /** Camera axes, for shapes that face the player. */
    final Vector3f right, up;

    Shapes(VertexConsumer out, MatrixStack.Entry entry, double camX, double camY, double camZ, Vector3f right,
            Vector3f up) {
        this.out = out;
        this.entry = entry;
        this.camX = camX;
        this.camY = camY;
        this.camZ = camZ;
        this.right = right;
        this.up = up;
    }

    void vertex(double x, double y, double z, int color) {
        count++;
        out.vertex(entry, (float) (x - camX), (float) (y - camY), (float) (z - camZ)).color(color);
    }

    /** A vertex already relative to the camera: the fast path for cached meshes. */
    void relative(float x, float y, float z, int color) {
        count++;
        out.vertex(entry, x, y, z).color(color);
    }

    static int alpha(int color, float a) {
        return (Math.max(0, Math.min(255, Math.round(a * 255))) << 24) | (color & 0xFFFFFF);
    }

    /** Eight directions round a circle, so dots need no trigonometry per frame. */
    private static final float[] COS = new float[9], SIN = new float[9];

    static {
        for (int i = 0; i < 9; i++) {
            COS[i] = (float) Math.cos(i * Math.PI / 4);
            SIN[i] = (float) Math.sin(i * Math.PI / 4);
        }
    }

    /** A soft round dot facing the camera: opaque centre, transparent rim. */
    void glow(double x, double y, double z, float radius, int color) {
        int rim = color & 0xFFFFFF;
        float cx = (float) (x - camX), cy = (float) (y - camY), cz = (float) (z - camZ);
        for (int i = 0; i < 8; i += 2) {
            relative(cx, cy, cz, color);
            billboard(cx, cy, cz, i, radius, rim);
            billboard(cx, cy, cz, i + 1, radius, color & 0x7FFFFFFF);
            billboard(cx, cy, cz, i + 2, radius, rim);
        }
    }

    private void billboard(float x, float y, float z, int direction, float radius, int color) {
        float cos = COS[direction] * radius, sin = SIN[direction] * radius;
        relative(x + right.x * cos + up.x * sin, y + right.y * cos + up.y * sin, z + right.z * cos + up.z * sin, color);
    }

    /** A tiny square facing the camera: a cheap stand-in for a distant dot. */
    void dot(double x, double y, double z, float radius, int color) {
        float cx = (float) (x - camX), cy = (float) (y - camY), cz = (float) (z - camZ);
        for (int i = 0; i < 8; i += 2) billboard(cx, cy, cz, i, radius, color);
    }

    /** A thin line facing the camera, with its own colour at each end. */
    void streak(double x1, double y1, double z1, double x2, double y2, double z2, float width, int c1, int c2) {
        double dx = x2 - x1, dy = y2 - y1, dz = z2 - z1;
        double vx = x1 - camX, vy = y1 - camY, vz = z1 - camZ;
        double sx = dy * vz - dz * vy, sy = dz * vx - dx * vz, sz = dx * vy - dy * vx;
        double len = Math.sqrt(sx * sx + sy * sy + sz * sz);
        if (len < 1e-6) return;
        double f = width / 2 / len;
        sx *= f;
        sy *= f;
        sz *= f;
        vertex(x1 - sx, y1 - sy, z1 - sz, c1);
        vertex(x1 + sx, y1 + sy, z1 + sz, c1);
        vertex(x2 + sx, y2 + sy, z2 + sz, c2);
        vertex(x2 - sx, y2 - sy, z2 - sz, c2);
    }

    /** A flat horizontal ring that fades towards its inner edge. */
    void ring(double x, double y, double z, float radius, float width, int color) {
        int inner = color & 0xFFFFFF;
        int steps = 40;
        for (int i = 0; i < steps; i++) {
            double a = i * Math.PI * 2 / steps, b = (i + 1) * Math.PI * 2 / steps;
            vertex(x + Math.cos(a) * radius, y, z + Math.sin(a) * radius, color);
            vertex(x + Math.cos(b) * radius, y, z + Math.sin(b) * radius, color);
            vertex(x + Math.cos(b) * (radius - width), y, z + Math.sin(b) * (radius - width), inner);
            vertex(x + Math.cos(a) * (radius - width), y, z + Math.sin(a) * (radius - width), inner);
        }
    }
}
