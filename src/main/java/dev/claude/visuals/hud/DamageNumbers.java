package dev.claude.visuals.hud;

import dev.claude.visuals.module.Modules;
import dev.claude.visuals.module.Theme;
import dev.claude.visuals.render.Gfx;
import dev.claude.visuals.world.WorldFx;
import java.util.Iterator;
import java.util.Locale;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.util.math.Vec3d;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Numbers that float up from a damaged target, projected onto the screen. */
final class DamageNumbers {
    private DamageNumbers() {}

    static void draw(Gfx g, float k) {
        MinecraftClient mc = MinecraftClient.getInstance();
        long now = System.currentTimeMillis();
        Camera camera = mc.gameRenderer.getCamera();
        Vec3d eye = camera.getCameraPos();
        Quaternionf inverse = new Quaternionf(camera.getRotation()).conjugate();
        double focal = g.height / 2.0 / Math.tan(Math.toRadians(WorldFx.fov) / 2);
        float base = g.alpha;
        for (Iterator<double[]> it = WorldFx.damage().iterator(); it.hasNext();) {
            double[] d = it.next(); // x, y, z, amount, time
            float t = (now - (long) d[4]) / 900f;
            if (t >= 1) {
                it.remove();
                continue;
            }
            if (!Modules.DAMAGE_NUMBERS.enabled) continue;
            Vector3f v = new Vector3f((float) (d[0] - eye.x), (float) (d[1] + t * 0.6 - eye.y), (float) (d[2] - eye.z));
            inverse.transform(v);
            if (v.z >= -0.1f) continue; // behind the camera
            float sx = (float) (g.width / 2.0 + v.x / -v.z * focal);
            float sy = (float) (g.height / 2.0 - v.y / -v.z * focal);
            g.alpha = base * (1 - t * t);
            String text = String.format(Locale.ROOT, "-%.1f", d[3]);
            g.textCentered(text, sx + 2 * k, sy + 2 * k, 22 * k, true, 0xC0000000);
            g.textCentered(text, sx, sy, 22 * k, true, Theme.accent());
        }
        g.alpha = base;
    }
}
