package dev.aurora.world;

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

    /** A soft round light facing the camera. */
    void glow(double x, double y, double z, float radius, int color) {
        float cx = (float) (x - camX), cy = (float) (y - camY), cz = (float) (z - camZ);
        float r = radius * 2.1f;
        soft(cx - (right.x + up.x) * r, cy - (right.y + up.y) * r, cz - (right.z + up.z) * r, -1, -1, color);
        soft(cx + (right.x - up.x) * r, cy + (right.y - up.y) * r, cz + (right.z - up.z) * r, 1, -1, color);
        soft(cx + (right.x + up.x) * r, cy + (right.y + up.y) * r, cz + (right.z + up.z) * r, 1, 1, color);
        soft(cx - (right.x - up.x) * r, cy - (right.y - up.y) * r, cz - (right.z - up.z) * r, -1, 1, color);
    }

    private void soft(float x, float y, float z, float u, float v, int color) {
        count++;
        Glow.add(x, y, z, u, v, color);
    }

    private void softAt(double x, double y, double z, float u, int color) {
        soft((float) (x - camX), (float) (y - camY), (float) (z - camZ), u, 0, color);
    }

    /** A tiny square facing the camera: a cheap stand-in for a distant dot. */
    void dot(double x, double y, double z, float radius, int color) {
        float cx = (float) (x - camX), cy = (float) (y - camY), cz = (float) (z - camZ);
        relative(cx - right.x * radius, cy - right.y * radius, cz - right.z * radius, color);
        relative(cx - up.x * radius, cy - up.y * radius, cz - up.z * radius, color);
        relative(cx + right.x * radius, cy + right.y * radius, cz + right.z * radius, color);
        relative(cx + up.x * radius, cy + up.y * radius, cz + up.z * radius, color);
    }

    /** A neon line facing the camera, with its own colour at each end. */
    void streak(double x1, double y1, double z1, double x2, double y2, double z2, float width, int c1, int c2) {
        double dx = x2 - x1, dy = y2 - y1, dz = z2 - z1;
        double vx = x1 - camX, vy = y1 - camY, vz = z1 - camZ;
        double sx = dy * vz - dz * vy, sy = dz * vx - dx * vz, sz = dx * vy - dy * vx;
        double len = Math.sqrt(sx * sx + sy * sy + sz * sz);
        if (len < 1e-6) return;
        double f = width * 1.5 / len;
        sx *= f;
        sy *= f;
        sz *= f;
        softAt(x1 - sx, y1 - sy, z1 - sz, -1, c1);
        softAt(x1 + sx, y1 + sy, z1 + sz, 1, c1);
        softAt(x2 + sx, y2 + sy, z2 + sz, 1, c2);
        softAt(x2 - sx, y2 - sy, z2 - sz, -1, c2);
    }

    /** A flat horizontal neon ring. */
    void ring(double x, double y, double z, float radius, float width, int color) {
        int steps = 48;
        float outer = radius + width * 0.5f, inner = Math.max(0, radius - width * 0.5f);
        for (int i = 0; i < steps; i++) {
            double a = i * Math.PI * 2 / steps, b = (i + 1) * Math.PI * 2 / steps;
            softAt(x + Math.cos(a) * outer, y, z + Math.sin(a) * outer, 1, color);
            softAt(x + Math.cos(b) * outer, y, z + Math.sin(b) * outer, 1, color);
            softAt(x + Math.cos(b) * inner, y, z + Math.sin(b) * inner, -1, color);
            softAt(x + Math.cos(a) * inner, y, z + Math.sin(a) * inner, -1, color);
        }
    }
}
