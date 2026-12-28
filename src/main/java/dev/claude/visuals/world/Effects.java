package dev.claude.visuals.world;

import dev.claude.visuals.module.Modules;
import dev.claude.visuals.module.Theme;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;

/** Target ESP, China hat, jump circles and hit sparks. */
final class Effects {
    private static final Random RANDOM = new Random();
    private static final List<double[]> CIRCLES = new ArrayList<>(); // x, y, z, age
    private static final List<double[]> SPARKS = new ArrayList<>(); // x, y, z, vx, vy, vz, age

    private static LivingEntity target;
    private static long targetSeen;
    private static int lastHurt;
    static long lastHit;
    private static boolean wasOnGround = true;

    private Effects() {}

    static void clear() {
        target = null;
        CIRCLES.clear();
        SPARKS.clear();
    }

    /** Game-state checks, once per tick. */
    static void tick(MinecraftClient mc) {
        if (mc.player == null) return;
        if (mc.targetedEntity instanceof LivingEntity living && living.isAlive()) {
            if (living != target) lastHurt = living.hurtTime;
            target = living;
            targetSeen = System.currentTimeMillis();
        }
        if (target != null && (!target.isAlive() || target.isRemoved()
                || System.currentTimeMillis() - targetSeen > 4000)) {
            target = null;
        }
        if (target != null) {
            if (target.hurtTime > lastHurt) {
                lastHit = System.currentTimeMillis();
                if (Modules.HIT_SPARKS.enabled) burst(target);
            }
            lastHurt = target.hurtTime;
        }

        boolean onGround = mc.player.isOnGround();
        if (wasOnGround && !onGround && mc.player.getVelocity().y > 0.1 && Modules.JUMP_CIRCLES.enabled) {
            CIRCLES.add(new double[] {mc.player.getX(), Math.floor(mc.player.getY()) + 0.03, mc.player.getZ(), 0});
        }
        wasOnGround = onGround;
    }

    private static void burst(LivingEntity e) {
        for (int i = 0; i < 24 && SPARKS.size() < 200; i++) {
            double a = RANDOM.nextDouble() * Math.PI * 2, speed = 1.5 + RANDOM.nextDouble() * 2.5;
            SPARKS.add(new double[] {e.getX(), e.getY() + e.getHeight() * 0.65, e.getZ(),
                    Math.cos(a) * speed, RANDOM.nextDouble() * 3.5 - 0.5, Math.sin(a) * speed, 0});
        }
    }

    static void render(Shapes s, float dt, float tickProgress) {
        MinecraftClient mc = MinecraftClient.getInstance();
        int accent = Theme.accent();
        double time = (System.currentTimeMillis() % 1_000_000) / 1000.0;

        for (Iterator<double[]> it = CIRCLES.iterator(); it.hasNext();) {
            double[] c = it.next();
            c[3] += dt;
            float t = (float) (c[3] / 0.9);
            if (t >= 1) {
                it.remove();
                continue;
            }
            float ease = 1 - (1 - t) * (1 - t);
            s.ring(c[0], c[1], c[2], 0.2f + 1.4f * ease, 0.45f, Shapes.alpha(accent, 1 - t));
        }

        for (Iterator<double[]> it = SPARKS.iterator(); it.hasNext();) {
            double[] p = it.next();
            p[6] += dt;
            float t = (float) (p[6] / 0.7);
            if (t >= 1) {
                it.remove();
                continue;
            }
            p[4] -= 9 * dt;
            p[0] += p[3] * dt;
            p[1] += p[4] * dt;
            p[2] += p[5] * dt;
            int color = Shapes.alpha(accent, 1 - t);
            s.streak(p[0], p[1], p[2], p[0] - p[3] * 0.07, p[1] - p[4] * 0.07, p[2] - p[5] * 0.07, 0.035f,
                    color, Shapes.alpha(accent, 0));
            s.glow(p[0], p[1], p[2], 0.05f, color);
        }

        if (Modules.TARGET_ESP.enabled && target != null) targetEsp(s, target, tickProgress, time, accent);

        if (Modules.CHINA_HAT.enabled && mc.player != null && !mc.options.getPerspective().isFirstPerson()) {
            hat(s, mc.player.getLerpedPos(tickProgress), mc.player.getHeight(), accent);
        }
    }

    private static void targetEsp(Shapes s, LivingEntity e, float tickProgress, double time, int accent) {
        Vec3d p = e.getLerpedPos(tickProgress);
        double speed = Modules.TARGET_ESP.speed.value / 100.0;
        float width = e.getWidth(), height = e.getHeight();
        switch ((int) Modules.TARGET_ESP.mode.value) {
            case 0 -> {
                double phase = time * speed * 2.4;
                double y = p.y + (Math.sin(phase) * 0.5 + 0.5) * height;
                double trail = -Math.cos(phase) * 0.45;
                float radius = width * 0.85f;
                int steps = 40;
                for (int i = 0; i < steps; i++) {
                    double a = i * Math.PI * 2 / steps, b = (i + 1) * Math.PI * 2 / steps;
                    double ax = p.x + Math.cos(a) * radius, az = p.z + Math.sin(a) * radius;
                    double bx = p.x + Math.cos(b) * radius, bz = p.z + Math.sin(b) * radius;
                    s.vertex(ax, y, az, Shapes.alpha(accent, 0.8f));
                    s.vertex(bx, y, bz, Shapes.alpha(accent, 0.8f));
                    s.vertex(bx, y + trail, bz, Shapes.alpha(accent, 0));
                    s.vertex(ax, y + trail, az, Shapes.alpha(accent, 0));
                    s.streak(ax, y, az, bx, y, bz, 0.025f, Shapes.alpha(accent, 1), Shapes.alpha(accent, 1));
                }
            }
            case 1 -> {
                for (int ghost = 0; ghost < 3; ghost++) {
                    for (int i = 0; i < 22; i++) {
                        double t = time * speed * 3.2 - i * 0.075;
                        double a = t + ghost * Math.PI * 2 / 3;
                        double y = p.y + height * 0.5 + Math.sin(t * 0.8 + ghost * 2.1) * height * 0.38;
                        float fade = 1 - i / 22f;
                        s.glow(p.x + Math.cos(a) * width, y, p.z + Math.sin(a) * width, 0.11f * fade + 0.02f,
                                Shapes.alpha(accent, fade * 0.85f));
                    }
                }
            }
            default -> {
                double y = p.y + height * 0.55;
                double spin = time * speed * 2;
                float r = 0.42f + (float) Math.sin(time * speed * 3) * 0.05f;
                for (int i = 0; i < 4; i++) {
                    double a = spin + i * Math.PI / 2;
                    double[] from = facing(s, p.x, y, p.z, a - 0.45, r);
                    double[] tip = facing(s, p.x, y, p.z, a, r * 1.25f);
                    double[] to = facing(s, p.x, y, p.z, a + 0.45, r);
                    int c = Shapes.alpha(accent, 0.95f);
                    s.streak(from[0], from[1], from[2], tip[0], tip[1], tip[2], 0.05f, Shapes.alpha(accent, 0.2f), c);
                    s.streak(tip[0], tip[1], tip[2], to[0], to[1], to[2], 0.05f, c, Shapes.alpha(accent, 0.2f));
                }
            }
        }
    }

    /** A point on a circle facing the camera, pulled forward so the body does not hide it. */
    private static double[] facing(Shapes s, double x, double y, double z, double angle, float radius) {
        double dx = s.camX - x, dy = s.camY - y, dz = s.camZ - z;
        double len = Math.max(0.01, Math.sqrt(dx * dx + dy * dy + dz * dz));
        double pull = Math.min(0.6, len / 2) / len;
        double cos = Math.cos(angle) * radius, sin = Math.sin(angle) * radius;
        return new double[] {x + dx * pull + s.right.x * cos + s.up.x * sin,
                y + dy * pull + s.right.y * cos + s.up.y * sin, z + dz * pull + s.right.z * cos + s.up.z * sin};
    }

    private static void hat(Shapes s, Vec3d p, float height, int accent) {
        double brim = p.y + height + 0.05, tip = brim + 0.28;
        float radius = 0.55f;
        int steps = 40;
        for (int i = 0; i < steps; i++) {
            double a = i * Math.PI * 2 / steps, b = (i + 1) * Math.PI * 2 / steps;
            double ax = p.x + Math.cos(a) * radius, az = p.z + Math.sin(a) * radius;
            double bx = p.x + Math.cos(b) * radius, bz = p.z + Math.sin(b) * radius;
            s.vertex(p.x, tip, p.z, Shapes.alpha(accent, 0.85f));
            s.vertex(ax, brim, az, Shapes.alpha(accent, 0.45f));
            s.vertex(bx, brim, bz, Shapes.alpha(accent, 0.45f));
            s.vertex(p.x, tip, p.z, Shapes.alpha(accent, 0.85f));
            s.streak(ax, brim, az, bx, brim, bz, 0.018f, Shapes.alpha(accent, 1), Shapes.alpha(accent, 1));
        }
    }
}
