package dev.cinder.render;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.textures.TextureFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.cinder.mixin.DrawContextAccessor;
import dev.cinder.module.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.ScreenRect;
import net.minecraft.client.gui.render.state.SimpleGuiElementRenderState;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.texture.TextureSetup;
import net.minecraft.util.Identifier;
import org.joml.Matrix3x2f;

/**
 * Liquid glass: a panel that shows the world behind it blurred and bent at the
 * edges. The world is copied once a frame, right before the interface is drawn.
 */
public final class Glass {
    private Glass() {}

    private static final RenderPipeline PIPELINE = RenderPipeline.builder()
            .withLocation(Identifier.of("cinder", "pipeline/glass"))
            .withVertexShader(Identifier.of("cinder", "core/glass"))
            .withFragmentShader(Identifier.of("cinder", "core/glass"))
            .withSampler("Sampler0")
            .withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
            .withUniform("Projection", UniformType.UNIFORM_BUFFER)
            .withBlend(BlendFunction.TRANSLUCENT)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withCull(false)
            .withVertexFormat(VertexFormats.POSITION_COLOR_TEXTURE_LIGHT_NORMAL, VertexFormat.DrawMode.QUADS)
            .build();

    private static GpuTexture copy;
    private static GpuTextureView view;
    private static boolean wanted, broken;

    /** Whether this device can run the glass shader. */
    public static boolean available() {
        return !broken;
    }

    private static boolean prepare() {
        if (broken) return false;
        try {
            Framebuffer main = MinecraftClient.getInstance().getFramebuffer();
            GpuTexture source = main.getColorAttachment();
            int w = source.getWidth(0), h = source.getHeight(0);
            if (copy == null || copy.getWidth(0) != w || copy.getHeight(0) != h) {
                if (copy == null && !RenderSystem.getDevice().precompilePipeline(PIPELINE).isValid()) {
                    throw new IllegalStateException("glass shader did not compile");
                }
                if (copy != null) {
                    view.close();
                    copy.close();
                }
                copy = RenderSystem.getDevice().createTexture("cinder glass",
                        GpuTexture.USAGE_COPY_DST | GpuTexture.USAGE_TEXTURE_BINDING, TextureFormat.RGBA8, w, h, 1, 1);
                view = RenderSystem.getDevice().createTextureView(copy);
            }
            return true;
        } catch (RuntimeException ex) {
            broken = true;
            System.err.println("[Cinder] liquid glass is off: " + ex);
            return false;
        }
    }

    /** Called right before the interface is drawn over the finished world. */
    public static void capture() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!wanted || copy == null || mc.world == null) return;
        wanted = false;
        GpuTexture source = mc.getFramebuffer().getColorAttachment();
        if (source.getWidth(0) != copy.getWidth(0) || source.getHeight(0) != copy.getHeight(0)) return;
        RenderSystem.getDevice().createCommandEncoder().copyTextureToTexture(source, copy, 0, 0, 0, 0, 0,
                copy.getWidth(0), copy.getHeight(0));
    }

    /** Coordinates are in the context's current space. Returns false if the caller must draw a plain panel. */
    static boolean draw(DrawContext ctx, int x, int y, int w, int h, int radius, int tint, float opacity) {
        if ((int) Theme.GLASS.value != 0 || !prepare()) return false;
        boolean blur = MinecraftClient.getInstance().world != null;
        wanted |= blur;
        Matrix3x2f pose = new Matrix3x2f(ctx.getMatrices());
        ((DrawContextAccessor) ctx).cinder$state()
                .addSimpleElement(new Panel(pose, x, y, w, h, radius, tint, opacity, blur, view));
        return true;
    }

    private record Panel(Matrix3x2f pose, int x, int y, int w, int h, int radius, int tint, float opacity,
            boolean blur, GpuTextureView texture) implements SimpleGuiElementRenderState {
        @Override
        public void setupVertices(VertexConsumer out) {
            vertex(out, x, y, -w / 2f, -h / 2f);
            vertex(out, x, y + h, -w / 2f, h / 2f);
            vertex(out, x + w, y + h, w / 2f, h / 2f);
            vertex(out, x + w, y, w / 2f, -h / 2f);
        }

        private void vertex(VertexConsumer out, float vx, float vy, float lx, float ly) {
            out.vertex(pose, vx, vy).color(tint).texture(lx, ly).light(w, h)
                    .normal(Math.min(127, radius) / 127f, blur ? 1 : 0, Math.max(0, Math.min(1, opacity)));
        }

        @Override
        public RenderPipeline pipeline() {
            return PIPELINE;
        }

        @Override
        public TextureSetup textureSetup() {
            return TextureSetup.of(texture, RenderSystem.getSamplerCache().get(FilterMode.LINEAR));
        }

        @Override
        public ScreenRect scissorArea() {
            return null;
        }

        @Override
        public ScreenRect bounds() {
            return new ScreenRect(x, y, w, h).transformEachVertex(pose);
        }
    }
}
