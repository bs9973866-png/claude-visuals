package dev.aurora.world;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.aurora.mixin.RenderLayerAccessor;
import java.util.Arrays;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

/**
 * Soft light quads with a shader falloff. They are collected during the frame
 * and drawn in one batch after the solid shapes.
 */
final class Glow {
    private Glow() {}

    private static final RenderPipeline PIPELINE = RenderPipeline.builder()
            .withLocation(Identifier.of("aurora", "pipeline/glow"))
            .withVertexShader(Identifier.of("aurora", "core/glow"))
            .withFragmentShader(Identifier.of("aurora", "core/glow"))
            .withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
            .withUniform("Projection", UniformType.UNIFORM_BUFFER)
            .withBlend(BlendFunction.TRANSLUCENT)
            .withDepthWrite(false)
            .withCull(false)
            .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, VertexFormat.DrawMode.QUADS)
            .build();

    private static RenderLayer layer;
    private static boolean checked;

    private static float[] data = new float[5 * 4096];
    private static int[] colors = new int[4096];
    private static int size;

    static void add(float x, float y, float z, float u, float v, int color) {
        if (size == colors.length) {
            colors = Arrays.copyOf(colors, size * 2);
            data = Arrays.copyOf(data, size * 10);
        }
        int at = size * 5;
        data[at] = x;
        data[at + 1] = y;
        data[at + 2] = z;
        data[at + 3] = u;
        data[at + 4] = v;
        colors[size++] = color;
    }

    static void flush(VertexConsumerProvider consumers, MatrixStack.Entry entry) {
        if (size == 0) return;
        if (!checked) {
            checked = true;
            if (RenderSystem.getDevice().precompilePipeline(PIPELINE).isValid()) {
                layer = RenderLayerAccessor.aurora$of("aurora_glow",
                        RenderSetup.builder(PIPELINE).translucent().expectedBufferSize(1 << 16).build());
            }
        }
        VertexConsumer out = consumers.getBuffer(layer != null ? layer : RenderLayers.debugQuads());
        for (int i = 0; i < size; i++) {
            int at = i * 5;
            VertexConsumer vertex = out.vertex(entry, data[at], data[at + 1], data[at + 2]);
            if (layer != null) vertex.texture(data[at + 3], data[at + 4]).color(colors[i]);
            else vertex.color((colors[i] & 0xFFFFFF) | ((colors[i] >>> 25) << 24));
        }
        size = 0;
    }
}
