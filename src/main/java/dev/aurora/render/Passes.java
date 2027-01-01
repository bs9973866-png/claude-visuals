package dev.aurora.render;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.textures.TextureFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.OptionalInt;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;

/** Small offscreen render targets and full-screen shader passes. */
final class Passes {
    private Passes() {}

    static final class Target {
        private GpuTexture texture;
        GpuTextureView view;
        int width, height;

        /** (Re)creates the texture when the size changes. */
        void resize(int w, int h) {
            w = Math.max(1, w);
            h = Math.max(1, h);
            if (texture != null && w == width && h == height) return;
            if (texture != null) {
                view.close();
                texture.close();
            }
            width = w;
            height = h;
            texture = RenderSystem.getDevice().createTexture("aurora target",
                    GpuTexture.USAGE_RENDER_ATTACHMENT | GpuTexture.USAGE_TEXTURE_BINDING, TextureFormat.RGBA8,
                    w, h, 1, 1);
            view = RenderSystem.getDevice().createTextureView(texture);
        }
    }

    static RenderPipeline.Builder screen(String shader) {
        return RenderPipeline.builder()
                .withLocation(Identifier.of("aurora", "pipeline/" + shader))
                .withVertexShader(Identifier.of("aurora", "core/screen"))
                .withFragmentShader(Identifier.of("aurora", "core/" + shader))
                .withoutBlend()
                .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                .withDepthWrite(false)
                .withCull(false)
                .withVertexFormat(VertexFormats.EMPTY, VertexFormat.DrawMode.TRIANGLES);
    }

    static RenderPipeline sampling(String shader) {
        return screen(shader).withSampler("Sampler0").build();
    }

    static RenderPipeline withInfo(String shader) {
        return screen(shader).withUniform("Info", UniformType.UNIFORM_BUFFER).build();
    }

    static boolean compiles(RenderPipeline pipeline) {
        return RenderSystem.getDevice().precompilePipeline(pipeline).isValid();
    }

    static void blit(RenderPipeline pipeline, GpuTextureView source, Target into) {
        try (RenderPass pass = RenderSystem.getDevice().createCommandEncoder()
                .createRenderPass(() -> "aurora blur", into.view, OptionalInt.empty())) {
            pass.setPipeline(pipeline);
            pass.bindTexture("Sampler0", source, RenderSystem.getSamplerCache().get(FilterMode.LINEAR));
            pass.draw(0, 3);
        }
    }
}
