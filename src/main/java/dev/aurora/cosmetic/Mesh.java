package dev.aurora.cosmetic;

import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;

/** Flat-coloured shapes in player model pixels (y points down, +z is behind). */
final class Mesh {
    private final MatrixStack.Entry entry;
    private final VertexConsumer out;
    private final float light;

    Mesh(MatrixStack.Entry entry, VertexConsumer out, float light) {
        this.entry = entry;
        this.out = out;
        this.light = light;
    }

    private void point(float x, float y, float z, int color) {
        out.vertex(entry, x / 16f, y / 16f, z / 16f).color(color);
    }

    private static int shade(int color, float f) {
        int r = Math.min(255, Math.round(((color >> 16) & 255) * f));
        int g = Math.min(255, Math.round(((color >> 8) & 255) * f));
        int b = Math.min(255, Math.round((color & 255) * f));
        return (color & 0xFF000000) | (r << 16) | (g << 8) | b;
    }

    /** A quad from four x, y, z points. */
    void quad(int color, float shading, float... p) {
        int c = shade(color, shading * light);
        for (int i = 0; i < 12; i += 3) point(p[i], p[i + 1], p[i + 2], c);
    }

    void box(float x, float y, float z, float w, float h, float d, int color) {
        float a = x + w, b = y + h, e = z + d;
        quad(color, 1.0f, x, y, z, a, y, z, a, y, e, x, y, e);
        quad(color, 0.55f, x, b, z, x, b, e, a, b, e, a, b, z);
        quad(color, 0.82f, x, y, z, x, b, z, a, b, z, a, y, z);
        quad(color, 0.82f, x, y, e, a, y, e, a, b, e, x, b, e);
        quad(color, 0.68f, x, y, z, x, y, e, x, b, e, x, b, z);
        quad(color, 0.68f, a, y, z, a, b, z, a, b, e, a, y, e);
    }
}
