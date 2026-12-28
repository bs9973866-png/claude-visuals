package dev.claude.visuals.pvp;

/** Server ticks per second, estimated from the time packets sent every 20 ticks. */
public final class Tps {
    private Tps() {}

    private static long lastPacket;
    public static float tps = 20;

    public static void packet() {
        long now = System.nanoTime();
        float seconds = (now - lastPacket) / 1e9f;
        if (lastPacket != 0 && seconds > 0.2f && seconds < 10) {
            tps += (Math.min(20, 20 / seconds) - tps) * 0.3f;
        }
        lastPacket = now;
    }

    public static void reset() {
        lastPacket = 0;
        tps = 20;
    }
}
