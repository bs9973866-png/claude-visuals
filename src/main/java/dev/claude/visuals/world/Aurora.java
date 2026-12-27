package dev.claude.visuals.world;

import dev.claude.visuals.module.Modules;
import dev.claude.visuals.module.Theme;

/** Waving light curtains far away, so terrain stays in front of them. */
final class Aurora {
    private static final int SEGMENTS = 72;

    private Aurora() {}

    static void render(Shapes s, int viewChunks) {
        double radius = Math.max(4, viewChunks) * 16 * 1.6;
        double time = (System.currentTimeMillis() % 10_000_000) / 1000.0;
        float strength = Modules.SKY.strength.value / 100f;
        int a = Modules.SKY.auroraColor(false), b = Modules.SKY.auroraColor(true);
        for (int band = 0; band < 3; band++) {
            double start = band * 2.2 + time * 0.008;
            double span = 2.6;
            double[] prev = null;
            float prevAlpha = 0;
            int prevColor = a;
            for (int i = 0; i <= SEGMENTS; i++) {
                float f = i / (float) SEGMENTS;
                double angle = start + f * span;
                double wave = Math.sin(f * 11 + time * 0.35 + band) * 0.05 + Math.sin(f * 27 - time * 0.6) * 0.02;
                double base = 0.34 + band * 0.13 + wave;
                double r = radius * (1 + Math.sin(f * 7 + time * 0.2 + band * 3) * 0.06);
                double x = s.camX + Math.cos(angle) * r, z = s.camZ + Math.sin(angle) * r;
                double low = s.camY + r * base, mid = low + r * 0.07, high = low + r * 0.34;
                // Fade the ends and let vertical rays shimmer.
                float alpha = (float) (Math.sin(f * Math.PI) * (0.6 + 0.4 * Math.sin(f * 90 + time * 1.7 + band))
                        * 0.5) * strength;
                int color = Theme.mix(a, b, (float) (Math.sin(f * 5 + time * 0.25 + band) * 0.5 + 0.5));
                double[] now = {x, z, low, mid, high};
                if (prev != null) {
                    s.vertex(prev[0], prev[2], prev[1], Shapes.alpha(prevColor, 0));
                    s.vertex(x, low, z, Shapes.alpha(color, 0));
                    s.vertex(x, mid, z, Shapes.alpha(color, alpha));
                    s.vertex(prev[0], prev[3], prev[1], Shapes.alpha(prevColor, prevAlpha));

                    s.vertex(prev[0], prev[3], prev[1], Shapes.alpha(prevColor, prevAlpha));
                    s.vertex(x, mid, z, Shapes.alpha(color, alpha));
                    s.vertex(x, high, z, Shapes.alpha(color, 0));
                    s.vertex(prev[0], prev[4], prev[1], Shapes.alpha(prevColor, 0));
                }
                prev = now;
                prevAlpha = alpha;
                prevColor = color;
            }
        }
    }
}
