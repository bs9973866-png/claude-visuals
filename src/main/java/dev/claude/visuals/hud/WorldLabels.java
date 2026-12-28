package dev.claude.visuals.hud;

import dev.claude.visuals.module.Modules;
import dev.claude.visuals.module.Theme;
import dev.claude.visuals.pvp.Data;
import dev.claude.visuals.pvp.Marks;
import dev.claude.visuals.render.Gfx;
import dev.claude.visuals.world.WorldFx;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.TntEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Vec3d;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Screen-space labels for things in the world: waypoints, TNT and nametags. */
final class WorldLabels {
    private WorldLabels() {}

    private static final EquipmentSlot[] GEAR = {EquipmentSlot.MAINHAND, EquipmentSlot.HEAD, EquipmentSlot.CHEST,
            EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.OFFHAND};

    private static Vec3d eye;
    private static Quaternionf inverse;
    private static double focal;

    /** Screen position of a world point, or null when it is behind the camera. */
    private static float[] project(Gfx g, double x, double y, double z) {
        Vector3f v = new Vector3f((float) (x - eye.x), (float) (y - eye.y), (float) (z - eye.z));
        inverse.transform(v);
        if (v.z >= -0.1f) return null;
        return new float[] {(float) (g.width / 2.0 + v.x / -v.z * focal), (float) (g.height / 2.0 - v.y / -v.z * focal)};
    }

    static void draw(Gfx g, float k) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null || mc.player == null) return;
        Camera camera = mc.gameRenderer.getCamera();
        eye = camera.getCameraPos();
        inverse = new Quaternionf(camera.getRotation()).conjugate();
        focal = g.height / 2.0 / Math.tan(Math.toRadians(WorldFx.fov) / 2);
        float delta = mc.getRenderTickCounter().getTickProgress(false);

        for (Data.Point p : Marks.visible(mc)) {
            float[] s = project(g, p.x + 0.5, p.y + 2, p.z + 0.5);
            if (s == null) continue;
            int distance = (int) Math.sqrt(mc.player.squaredDistanceTo(p.x + 0.5, p.y, p.z + 0.5));
            label(g, p.name + "  " + distance + " м", s[0], s[1], Theme.TEXT, k);
        }

        if (Modules.TNT_TIMER.enabled) {
            for (Entity e : mc.world.getEntities()) {
                if (!(e instanceof TntEntity tnt) || e.squaredDistanceTo(mc.player) > 48 * 48) continue;
                Vec3d at = e.getLerpedPos(delta);
                float[] s = project(g, at.x, at.y + 1.3, at.z);
                if (s == null) continue;
                float seconds = tnt.getFuse() / 20f;
                label(g, String.format(java.util.Locale.ROOT, "%.1f", seconds), s[0], s[1],
                        seconds < 1.5f ? 0xFFE05050 : Theme.TEXT, k);
            }
        }

        if (Modules.NAMETAGS.enabled) {
            for (PlayerEntity p : mc.world.getPlayers()) {
                if (p == mc.player || p.isInvisible() || p.isSneaking() || p.squaredDistanceTo(mc.player) > 64 * 64
                        // Never through walls: only players you can actually see.
                        || !mc.player.canSee(p)) {
                    continue;
                }
                Vec3d at = p.getLerpedPos(delta);
                float[] s = project(g, at.x, at.y + p.getHeight() + 0.45, at.z);
                if (s == null) continue;
                nametag(g, p, s[0], s[1], k);
            }
        }
    }

    private static void label(Gfx g, String text, float cx, float cy, int color, float k) {
        float w = g.textWidth(text, 14 * k, true) + 16 * k;
        g.round(cx - w / 2, cy - 11 * k, w, 22 * k, 7 * k, Theme.hudBackground());
        g.textCentered(text, cx, cy, 14 * k, true, color);
    }

    private static void nametag(Gfx g, PlayerEntity p, float cx, float cy, float k) {
        String name = p.getName().getString();
        boolean friend = Modules.FRIENDS.enabled && Data.isFriend(name);
        float hp = p.getHealth() + p.getAbsorptionAmount();
        String health = String.valueOf((int) Math.ceil(hp));
        float nameW = g.textWidth(name, 14 * k, true);
        float w = nameW + g.textWidth(health, 14 * k, true) + 26 * k;
        float x = cx - w / 2, y = cy - 26 * k;
        g.round(x, y, w, 24 * k, 7 * k, Theme.hudBackground());
        g.text(name, x + 9 * k, y + 11 * k, 14 * k, true, friend ? 0xFF7FB77E : Theme.TEXT);
        g.text(health, x + nameW + 17 * k, y + 11 * k, 14 * k, true, Theme.accent());
        float ratio = Math.min(1, p.getHealth() / p.getMaxHealth());
        g.round(x + 6 * k, y + 20 * k, (w - 12 * k) * ratio, 2 * k, k, Theme.mix(0xFFE05050, 0xFF7FB77E, ratio));
        int n = 0;
        for (EquipmentSlot slot : GEAR) {
            if (!p.getEquippedStack(slot).isEmpty()) n++;
        }
        float ix = cx - n * 9 * k;
        for (EquipmentSlot slot : GEAR) {
            ItemStack stack = p.getEquippedStack(slot);
            if (stack.isEmpty()) continue;
            g.item(stack, ix, y - 20 * k, 18 * k);
            ix += 18 * k;
        }
    }
}
