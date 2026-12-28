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

    static int alpha(int color, float a) {
        return (Math.max(0, Math.min(255, Math.round(a * 255))) << 24) | (color & 0xFFFFFF);
    }

    /** A soft round dot facing the camera: opaque centre, transparent rim. */
    void glow(double x, double y, double z, float radius, int color) {
        int rim = color & 0xFFFFFF;
        for (int i = 0; i < 4; i++) {
            float a = (float) (i * Math.PI / 2), b = a + (float) (Math.PI / 4), c = a + (float) (Math.PI / 2);
            vertex(x, y, z, color);
            billboard(x, y, z, a, radius, rim);
            billboard(x, y, z, b, radius, color & 0x7FFFFFFF);
            billboard(x, y, z, c, radius, rim);
        }
    }

    private void billboard(double x, double y, double z, float angle, float radius, int color) {
        float cos = (float) Math.cos(angle) * radius, sin = (float) Math.sin(angle) * radius;
        vertex(x + right.x * cos + up.x * sin, y + right.y * cos + up.y * sin, z + right.z * cos + up.z * sin, color);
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
