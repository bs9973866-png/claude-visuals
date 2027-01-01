package dev.aurora.render;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.aurora.module.Theme;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.OptionalInt;

/** The living northern-lights sky behind our menus, rendered at half size. */
final class Backdrop {
    private Backdrop() {}

    static final Passes.Target TARGET = new Passes.Target();
    private static final long START = System.currentTimeMillis();
    private static RenderPipeline pipeline;
    private static GpuBuffer info;
    private static ByteBuffer data;

    /** Returns false if this device cannot run the shader. */
    static boolean prepare(int width, int height) {
        if (pipeline == null) {
            pipeline = Passes.withInfo("aurora");
            if (!Passes.compiles(pipeline)) throw new IllegalStateException("aurora shader did not compile");
            info = RenderSystem.getDevice().createBuffer(() -> "aurora info",
                    GpuBuffer.USAGE_UNIFORM | GpuBuffer.USAGE_COPY_DST, 48);
            data = ByteBuffer.allocateDirect(48).order(ByteOrder.nativeOrder());
        }
        TARGET.resize(width / 2, height / 2);
        return true;
    }

    static void render() {
        data.clear();
        data.putFloat((System.currentTimeMillis() - START) / 1000f + 20);
        data.putFloat(TARGET.width / (float) TARGET.height).putFloat(0).putFloat(0);
        color(Theme.accent());
        color(Theme.accent2());
        data.flip();
        RenderSystem.getDevice().createCommandEncoder().writeToBuffer(info.slice(), data);
        try (RenderPass pass = RenderSystem.getDevice().createCommandEncoder()
                .createRenderPass(() -> "aurora sky", TARGET.view, OptionalInt.empty())) {
            pass.setPipeline(pipeline);
            pass.setUniform("Info", info);
            pass.draw(0, 3);
        }
    }

    private static void color(int rgb) {
        data.putFloat((rgb >> 16 & 255) / 255f).putFloat((rgb >> 8 & 255) / 255f).putFloat((rgb & 255) / 255f)
                .putFloat(1);
    }
}
