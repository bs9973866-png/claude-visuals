package dev.aurora.render;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.aurora.mixin.DrawContextAccessor;
import dev.aurora.module.Theme;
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
 * edges. The screen is blurred once a frame for all panels, right before the
 * interface is drawn, so each panel costs a single texture read.
 */
public final class Glass {
    private Glass() {}

    private static final RenderPipeline PIPELINE = RenderPipeline.builder()
            .withLocation(Identifier.of("aurora", "pipeline/glass"))
            .withVertexShader(Identifier.of("aurora", "core/glass"))
            .withFragmentShader(Identifier.of("aurora", "core/glass"))
            .withSampler("Sampler0")
            .withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
            .withUniform("Projection", UniformType.UNIFORM_BUFFER)
            .withBlend(BlendFunction.TRANSLUCENT)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withCull(false)
            .withVertexFormat(VertexFormats.POSITION_COLOR_TEXTURE_LIGHT_NORMAL, VertexFormat.DrawMode.QUADS)
            .build();

    private static final RenderPipeline BACKDROP = RenderPipeline.builder()
            .withLocation(Identifier.of("aurora", "pipeline/backdrop"))
            .withVertexShader(Identifier.of("aurora", "core/glass"))
            .withFragmentShader(Identifier.of("aurora", "core/backdrop"))
            .withSampler("Sampler0")
            .withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
            .withUniform("Projection", UniformType.UNIFORM_BUFFER)
            .withBlend(BlendFunction.TRANSLUCENT)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withCull(false)
            .withVertexFormat(VertexFormats.POSITION_COLOR_TEXTURE_LIGHT_NORMAL, VertexFormat.DrawMode.QUADS)
            .build();

    /** Dual Kawase blur: three steps down, two up. The result is half the screen size. */
    private static final Passes.Target HALF = new Passes.Target(), QUARTER = new Passes.Target(),
            EIGHTH = new Passes.Target();
    private static RenderPipeline down, up;
    private static boolean wanted, sky, broken;

    /** Whether this device can run the glass shader. */
    public static boolean available() {
        return !broken;
    }

    private static boolean prepare() {
        if (broken) return false;
        try {
            if (down == null) {
                down = Passes.sampling("blur_down");
                up = Passes.sampling("blur_up");
                if (!Passes.compiles(PIPELINE) || !Passes.compiles(BACKDROP) || !Passes.compiles(down)
                        || !Passes.compiles(up)) {
                    throw new IllegalStateException("glass shaders did not compile");
                }
            }
            Framebuffer main = MinecraftClient.getInstance().getFramebuffer();
            int w = main.textureWidth, h = main.textureHeight;
            HALF.resize(w / 2, h / 2);
            QUARTER.resize(w / 4, h / 4);
            EIGHTH.resize(w / 8, h / 8);
            return true;
        } catch (RuntimeException ex) {
            broken = true;
            System.err.println("[Aurora] liquid glass is off: " + ex);
            return false;
        }
    }

    /** Called right before the interface is drawn: prepares what the glass will show. */
    public static void capture() {
        MinecraftClient mc = MinecraftClient.getInstance();
        boolean drawSky = sky, blur = wanted;
        sky = wanted = false;
        if (broken || (!drawSky && !blur)) return;
        GpuTextureView source = mc.getFramebuffer().getColorAttachmentView();
        if (drawSky) {
            Backdrop.render();
            source = Backdrop.TARGET.view;
        }
        if (!blur) return;
        Passes.blit(down, source, HALF);
        Passes.blit(down, HALF.view, QUARTER);
        Passes.blit(down, QUARTER.view, EIGHTH);
        Passes.blit(up, EIGHTH.view, QUARTER);
        Passes.blit(up, QUARTER.view, HALF);
    }

    /** Fills the area with the northern-lights sky. Returns false if the device cannot. */
    static boolean backdrop(DrawContext ctx, int w, int h) {
        if (!prepare()) return false;
        try {
            var window = MinecraftClient.getInstance().getWindow();
            Backdrop.prepare(window.getFramebufferWidth(), window.getFramebufferHeight());
        } catch (RuntimeException ex) {
            System.err.println("[Aurora] sky is off: " + ex);
            return false;
        }
        sky = true;
        ((DrawContextAccessor) ctx).aurora$state().addSimpleElement(new Panel(BACKDROP,
                new Matrix3x2f(ctx.getMatrices()), 0, 0, w, h, 0, 0xFFFFFFFF, 1, false, Backdrop.TARGET.view));
        return true;
    }

    /** Coordinates are in the context's current space. Returns false if the caller must draw a plain panel. */
    static boolean draw(DrawContext ctx, int x, int y, int w, int h, int radius, int tint, float opacity) {
        if ((int) Theme.GLASS.value != 0 || !prepare()) return false;
        boolean blur = MinecraftClient.getInstance().world != null || sky;
        wanted |= blur;
        Matrix3x2f pose = new Matrix3x2f(ctx.getMatrices());
        ((DrawContextAccessor) ctx).aurora$state()
                .addSimpleElement(new Panel(PIPELINE, pose, x, y, w, h, radius, tint, opacity, blur, HALF.view));
        return true;
    }

    private record Panel(RenderPipeline pipeline, Matrix3x2f pose, int x, int y, int w, int h, int radius, int tint, float opacity,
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
