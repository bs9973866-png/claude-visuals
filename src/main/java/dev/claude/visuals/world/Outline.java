package dev.claude.visuals.world;

import dev.claude.visuals.module.BlockOutlineModule;
import dev.claude.visuals.module.Modules;
import dev.claude.visuals.module.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.shape.VoxelShape;

/** Animated frame around the block under the crosshair. */
final class Outline {
    private static final double[] box = new double[6];
    private static boolean visible;

    private Outline() {}

    static void render(Shapes s, MinecraftClient mc, float dt) {
        HitResult hit = mc.crosshairTarget;
        if (mc.options.hudHidden || !(hit instanceof BlockHitResult block) || hit.getType() != HitResult.Type.BLOCK) {
            visible = false;
            return;
        }
        BlockPos pos = block.getBlockPos();
        VoxelShape shape = mc.world.getBlockState(pos).getOutlineShape(mc.world, pos);
        if (shape.isEmpty()) {
            visible = false;
            return;
        }
        Box b = shape.getBoundingBox();
        double e = 0.004;
        double[] goal = {pos.getX() + b.minX - e, pos.getY() + b.minY - e, pos.getZ() + b.minZ - e,
                pos.getX() + b.maxX + e, pos.getY() + b.maxY + e, pos.getZ() + b.maxZ + e};
        BlockOutlineModule m = Modules.BLOCK_OUTLINE;
        float t = visible && m.glide.on() ? 1 - (float) Math.exp(-18 * dt) : 1;
        for (int i = 0; i < 6; i++) box[i] += (goal[i] - box[i]) * t;
        visible = true;

        float glow = m.pulse.on() ? (float) (0.75 + 0.25 * Math.sin(System.currentTimeMillis() / 250.0)) : 1;
        int accent = Theme.accent();
        int line = Shapes.alpha(accent, glow);
        float width = m.width.value * 0.006f;
        for (int axis = 0; axis < 3; axis++) {
            for (int u = 0; u < 2; u++) {
                for (int v = 0; v < 2; v++) {
                    double[] from = corner(axis, 0, u, v), to = corner(axis, 1, u, v);
                    s.streak(from[0], from[1], from[2], to[0], to[1], to[2], width, line, line);
                }
            }
        }
        if (m.fill.value <= 0) return;
        int fill = Shapes.alpha(accent, m.fill.value / 100f * glow);
        for (int axis = 0; axis < 3; axis++) {
            for (int side = 0; side < 2; side++) {
                for (int[] uv : new int[][] {{0, 0}, {1, 0}, {1, 1}, {0, 1}}) {
                    double[] p = corner(axis, side, uv[0], uv[1]);
                    s.vertex(p[0], p[1], p[2], fill);
                }
            }
        }
    }

    /** Box corner: {@code a} picks min/max on {@code axis}, {@code u} and {@code v} on the other two. */
    private static double[] corner(int axis, int a, int u, int v) {
        int[] pick = new int[3];
        pick[axis] = a;
        pick[(axis + 1) % 3] = u;
        pick[(axis + 2) % 3] = v;
        return new double[] {box[pick[0] * 3], box[1 + pick[1] * 3], box[2 + pick[2] * 3]};
    }
}
