package dev.aurora.world;

import dev.aurora.module.Modules;
import dev.aurora.lyrics.Lyrics;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.world.World;
import org.joml.Vector3f;

/** Entry point for everything drawn in the 3D world. */
public final class WorldFx {
    private static long lastFrame;
    /** CPU time and vertex count of the last frame, for profiling. */
    public static long nanos;
    public static int vertices;
    private static ClientWorld lastWorld;
    /** Current world field of view in degrees, for projecting onto the screen. */
    public static float fov = 70;

    public static java.util.List<double[]> damage() {
        return Effects.DAMAGE;
    }

    private WorldFx() {}

    /** When the targeted entity last took damage. */
    public static long lastHit() {
        return Effects.lastHit;
    }

    public static void init() {
        WorldRenderEvents.AFTER_ENTITIES.register(WorldFx::render);
        // Returning false hides the vanilla outline.
        WorldRenderEvents.BEFORE_BLOCK_OUTLINE.register((context, state) -> !Modules.BLOCK_OUTLINE.enabled);
    }

    public static void tick(MinecraftClient mc) {
        if (mc.world != lastWorld) {
            lastWorld = mc.world;
            Effects.clear();
            Weather.clear();
            Drifts.clear();
            Ambient.clear();
            LyricsFx.clear();
            if (mc.world == null) Lyrics.stop();
        }
        if (mc.world == null) return;
        Effects.tick(mc);
        if (Modules.ATMOSPHERE.enabled && Modules.ATMOSPHERE.hideVanilla.on()) {
            mc.world.setRainGradient(0); // client-side visual only
        }
    }

    private static void render(WorldRenderContext context) {
        MinecraftClient mc = MinecraftClient.getInstance();
        ClientWorld world = mc.world;
        if (world == null || mc.player == null || context.consumers() == null) return;

        long now = System.nanoTime();
        float dt = lastFrame == 0 ? 0 : Math.min(0.1f, (now - lastFrame) / 1e9f);
        lastFrame = now;

        Camera camera = mc.gameRenderer.getCamera();
        Vector3f right = camera.getRotation().transform(new Vector3f(1, 0, 0));
        Vector3f up = camera.getRotation().transform(new Vector3f(0, 1, 0));
        var pos = camera.getCameraPos();
        Shapes.count = 0;
        Shapes shapes = new Shapes(context.consumers().getBuffer(RenderLayers.debugQuads()),
                context.matrices().peek(), pos.x, pos.y, pos.z, right, up);

        if (Modules.SKY.enabled && Modules.SKY.aurora.on() && world.getRegistryKey() == World.OVERWORLD) {
            SkyAurora.render(shapes, mc.options.getViewDistance().getValue());
        }
        if (Modules.BLOCK_OUTLINE.enabled) Outline.render(shapes, mc, dt);

        if (Modules.ATMOSPHERE.enabled) {
            // 1 at noon, about 0.25 at midnight.
            double angle = (world.getTimeOfDay() % 24000 - 6000) / 24000.0 * Math.PI * 2;
            float day = (float) Math.max(0.25, Math.min(1, 0.6 + Math.cos(angle) * 0.9));
            boolean snow = (int) Modules.ATMOSPHERE.weather.value == 0;
            if (snow && Modules.ATMOSPHERE.drifts.on()) Drifts.render(shapes, world, day);
            Weather.render(shapes, world, dt, Math.max(0.4f, day));
        }
        float tickProgress = mc.getRenderTickCounter().getTickProgress(false);
        Ambient.render(shapes, world, dt, tickProgress);
        Effects.render(shapes, dt, tickProgress);
        MarkFx.render(shapes, mc, tickProgress);
        LyricsFx.sparkles(shapes, mc);
        Glow.flush(context.consumers(), context.matrices().peek());
        LyricsFx.text(context, mc, dt);
        vertices = Shapes.count;
        nanos = System.nanoTime() - now;
    }
}
