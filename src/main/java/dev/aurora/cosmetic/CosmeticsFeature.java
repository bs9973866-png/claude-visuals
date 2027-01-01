package dev.aurora.cosmetic;

import dev.aurora.module.CosmeticsModule;
import dev.aurora.module.Modules;
import dev.aurora.module.Theme;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.Items;

/** Draws the chosen hat, wings, cape and pet on your own player model. */
public final class CosmeticsFeature extends FeatureRenderer<PlayerEntityRenderState, PlayerEntityModel> {
    private CosmeticsFeature(FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> context) {
        super(context);
    }

    @SuppressWarnings("unchecked")
    public static void init() {
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
            if (renderer instanceof PlayerEntityRenderer<?> player) {
                helper.register(new CosmeticsFeature(
                        (FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel>) (Object) player));
            }
        });
    }

    @Override
    public void render(MatrixStack matrices, OrderedRenderCommandQueue queue, int light, PlayerEntityRenderState state,
            float limbAngle, float limbDistance) {
        MinecraftClient mc = MinecraftClient.getInstance();
        CosmeticsModule c = Modules.COSMETICS;
        if (!c.enabled || mc.player == null || state.id != mc.player.getId() || state.invisible) return;
        float brightness = Math.max(0.4f, Math.max((light >> 4) & 15, (light >> 20) & 15) / 15f);
        float age = state.age, walk = Math.min(1, state.limbSwingAmplitude);
        boolean elytra = state.equippedChestStack.isOf(Items.ELYTRA);
        PlayerEntityModel model = getContextModel();

        int hat = (int) c.hat.value;
        if (hat > 0) {
            matrices.push();
            model.head.applyTransform(matrices);
            queue.submitCustom(matrices, RenderLayers.debugQuads(),
                    (entry, out) -> hat(new Mesh(entry, out, hat == 3 ? 1 : brightness), hat, age));
            matrices.pop();
        }
        int wings = (int) c.wings.value, cape = (int) c.cape.value;
        if (!elytra && (wings > 0 || cape > 0)) {
            matrices.push();
            model.body.applyTransform(matrices);
            queue.submitCustom(matrices, RenderLayers.debugQuads(), (entry, out) -> {
                Mesh mesh = new Mesh(entry, out, brightness);
                if (cape > 0) cape(mesh, cape, age, walk);
                if (wings > 0) wings(mesh, wings, age, walk);
            });
            matrices.pop();
        }
        int pet = (int) c.pet.value;
        if (pet > 0) {
            matrices.push();
            matrices.translate(-15 / 16f, (-5 + (float) Math.sin(age * 0.09f) * 1.5f) / 16f, 3 / 16f);
            queue.submitCustom(matrices, RenderLayers.debugQuads(),
                    (entry, out) -> pet(new Mesh(entry, out, brightness), pet, age));
            matrices.pop();
        }
    }

    private static void hat(Mesh m, int kind, float age) {
        switch (kind) {
            case 1 -> {
                m.box(-6, -9.5f, -6, 12, 1.2f, 12, 0xFF1B1724);
                m.box(-4, -16, -4, 8, 6.5f, 8, 0xFF1B1724);
                m.box(-4.1f, -11.2f, -4.1f, 8.2f, 1.7f, 8.2f, Theme.accent());
            }
            case 2 -> {
                int gold = 0xFFFFC93C;
                m.box(-4.6f, -10.5f, -4.6f, 9.2f, 2.2f, 1, gold);
                m.box(-4.6f, -10.5f, 3.6f, 9.2f, 2.2f, 1, gold);
                m.box(-4.6f, -10.5f, -3.6f, 1, 2.2f, 7.2f, gold);
                m.box(3.6f, -10.5f, -3.6f, 1, 2.2f, 7.2f, gold);
                for (float x : new float[] {-4.6f, -0.7f, 3.2f}) {
                    m.box(x, -13, -4.6f, 1.4f, 2.5f, 1, gold);
                    m.box(x, -13, 3.6f, 1.4f, 2.5f, 1, gold);
                }
                m.box(-0.8f, -10, -4.9f, 1.6f, 1.4f, 0.4f, 0xFFE8435A);
            }
            case 3 -> {
                float y = -13 + (float) Math.sin(age * 0.08f) * 0.7f;
                for (int i = 0; i < 24; i++) {
                    double a = i * Math.PI / 12 + age * 0.02f;
                    m.box((float) Math.cos(a) * 5 - 0.75f, y, (float) Math.sin(a) * 5 - 0.75f, 1.5f, 0.9f, 1.5f,
                            i % 2 == 0 ? 0xFFFFE066 : 0xFFFFF3B0);
                }
            }
            default -> {
                int cloth = 0xFF3D2670;
                m.box(-7, -9.6f, -7, 14, 1, 14, cloth);
                m.box(-4.5f, -12, -4.5f, 9, 2.6f, 9, cloth);
                m.box(-4.6f, -10.8f, -4.6f, 9.2f, 1.3f, 9.2f, Theme.accent2());
                m.box(-3, -14.5f, -3, 6, 2.6f, 6, cloth);
                m.box(-1.8f, -17, -1.2f, 3.6f, 2.6f, 3.6f, cloth);
                m.box(-0.8f, -18.5f, 1, 2, 2, 4, cloth);
            }
        }
    }

    private static void cape(Mesh m, int kind, float age, float walk) {
        float angle = 0.12f + walk * 0.9f + (float) Math.sin(age * 0.07f) * 0.03f;
        float y = 0.3f, z = 2.3f;
        for (int i = 0; i < 8; i++) {
            float bend = angle * (0.7f + i * 0.08f) + (float) Math.sin(age * 0.3f - i * 0.8f) * 0.07f * walk;
            float ny = y + 2f * (float) Math.cos(bend), nz = z + 2f * (float) Math.sin(bend);
            float t = i / 7f;
            int color = switch (kind) {
                case 1 -> Theme.gradient(t);
                case 2 -> Theme.mix(0xFFE23B4E, 0xFF8E1230, t);
                case 3 -> Theme.mix(0xFF23264A, 0xFF0B0C18, t);
                default -> 0xFF000000 | java.awt.Color.HSBtoRGB(t * 0.8f + age * 0.01f, 0.75f, 1f);
            };
            m.quad(color, 1f - (i % 2) * 0.05f, -5, y, z, 5, y, z, 5, ny, nz, -5, ny, nz);
            y = ny;
            z = nz;
        }
        if (kind == 3) {
            m.box(-1.5f, 5, 3.2f + angle * 6, 1, 1, 0.3f, 0xFFFFF3B0);
            m.box(2, 9, 3.8f + angle * 10, 0.8f, 0.8f, 0.3f, 0xFFFFFFFF);
        }
    }

    /** Each row is x, y of four corners (x away from the spine) followed by a shade index. */
    private static final float[][] FEATHERS = {
        {0, 1, 7, -5, 9, -2, 1, 4, 0}, {7, -5, 17, -9, 18, -6, 9, -2, 0},
        {1, 3, 9, -2, 11, 2, 2, 5, 1}, {9, -2, 18, -6, 16, -1, 11, 2, 1},
        {2, 5, 11, 2, 11, 7, 3, 7, 0}, {11, 2, 16, -1, 15, 5, 11, 7, 0},
        {2, 7, 7, 6, 7, 12, 3, 9, 1}, {7, 6, 11, 5, 11, 11, 8, 11, 1},
    };
    private static final float[][] MEMBRANE = {
        {0, 1, 9, -6, 8, -3, 0, 4, 1}, {9, -6, 18, -8, 17, -6, 8, -3, 1},
        {0, 4, 8, -3, 8, 8, 1, 7, 0}, {8, -3, 17, -6, 13, 5, 8, 8, 0},
        {17, -6, 19, 7, 15, 2, 13, 5, 0},
    };
    private static final float[][] BUTTERFLY = {
        {0, 2, 6, -7, 14, -8, 3, 3, 0}, {3, 3, 14, -8, 16, -2, 9, 4, 1},
        {0, 3, 3, 3, 9, 4, 1, 5, 1}, {0, 5, 9, 5, 11, 10, 4, 9, 0},
        {0, 5, 4, 9, 6, 13, 2, 11, 1},
    };

    private static void wings(Mesh m, int kind, float age, float walk) {
        float speed = kind == 3 ? 0.35f : 0.11f;
        float flap = 0.38f + (float) Math.sin(age * (speed + walk * 0.12f)) * (kind == 3 ? 0.45f : 0.22f);
        float cos = (float) Math.cos(flap), sin = (float) Math.sin(flap);
        float[][] shape = kind == 1 ? FEATHERS : kind == 3 ? BUTTERFLY : MEMBRANE;
        int first = switch (kind) {
            case 1 -> 0xFFFFFFFF;
            case 2 -> 0xFFB52D3A;
            case 3 -> Theme.accent();
            default -> 0xFF4A2670;
        };
        int second = switch (kind) {
            case 1 -> 0xFFD5ECFF;
            case 2 -> 0xFF5A1620;
            case 3 -> Theme.accent2();
            default -> 0xFF1E0E33;
        };
        for (int side = -1; side <= 1; side += 2) {
            for (int i = 0; i < shape.length; i++) {
                float[] q = shape[i];
                float[] p = new float[12];
                for (int v = 0; v < 4; v++) {
                    float out = q[v * 2];
                    p[v * 3] = side * (1 + out * cos);
                    p[v * 3 + 1] = q[v * 2 + 1];
                    // The layers are nudged apart so they do not flicker.
                    p[v * 3 + 2] = 2.6f + out * sin + i * 0.02f;
                }
                m.quad(q[8] == 0 ? first : second, 1f, p);
            }
        }
    }

    private static void pet(Mesh m, int kind, float age) {
        switch (kind) {
            case 1 -> {
                int fur = 0xFFF28A33;
                m.box(-3, -3, -3, 6, 5, 5, fur);
                m.box(-3, -5, -2, 1.8f, 2, 1.2f, 0xFF3A2016);
                m.box(1.2f, -5, -2, 1.8f, 2, 1.2f, 0xFF3A2016);
                m.box(-1.8f, -0.5f, -4.4f, 3.6f, 2.5f, 1.4f, 0xFFFFF4E6);
                m.box(-0.6f, -0.6f, -4.7f, 1.2f, 1, 0.4f, 0xFF20161A);
                m.box(-2.2f, -2, -3.2f, 1, 1.3f, 0.3f, 0xFF20161A);
                m.box(1.2f, -2, -3.2f, 1, 1.3f, 0.3f, 0xFF20161A);
                m.box(-2.2f, 2, -1, 4.4f, 3.5f, 5, fur);
                float wag = (float) Math.sin(age * 0.2f) * 1.5f;
                m.box(-1.3f + wag, 1, 4, 2.6f, 2.6f, 3.5f, fur);
                m.box(-1.1f + wag * 1.3f, 0.6f, 7.3f, 2.2f, 2.2f, 2, 0xFFFFF4E6);
            }
            case 2 -> {
                int sheet = 0xD8F4F7FF;
                m.box(-3, -5, -3, 6, 8, 6, sheet);
                for (int i = 0; i < 3; i++) {
                    float drop = 1.5f + (float) Math.sin(age * 0.2f + i * 2) * 0.6f;
                    m.box(-3 + i * 2.3f, 3, -3, 1.4f, drop, 6, sheet);
                }
                m.box(-2, -2.5f, -3.3f, 1.2f, 1.8f, 0.3f, 0xFF25213A);
                m.box(0.8f, -2.5f, -3.3f, 1.2f, 1.8f, 0.3f, 0xFF25213A);
            }
            default -> {
                float squash = (float) Math.sin(age * 0.18f) * 0.6f;
                m.box(-2, -1.5f + squash, -2, 4, 4 - squash, 4, 0xFF4E9B48);
                m.box(-1.6f, -0.6f + squash, -3.9f, 1, 1.2f, 0.3f, 0xFF12240F);
                m.box(0.6f, -0.6f + squash, -3.9f, 1, 1.2f, 0.3f, 0xFF12240F);
                m.box(-3.5f - squash / 2, -3 + squash * 2, -3.5f - squash / 2, 7 + squash, 7 - squash * 2,
                        7 + squash, 0x7078D96C);
            }
        }
    }
}
