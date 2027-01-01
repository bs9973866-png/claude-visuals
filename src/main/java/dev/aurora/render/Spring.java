package dev.aurora.render;

/** A value that overshoots a little on its way to the target. */
public final class Spring {
    public float value;
    private float velocity;
    private long last;

    public float to(float target) {
        long now = System.nanoTime();
        float dt = last == 0 ? 1 : Math.min(0.05f, (now - last) / 1e9f);
        // The first call, or a long pause, jumps straight there.
        if (last == 0 || now - last > 500_000_000L) {
            value = target;
            velocity = 0;
        } else {
            for (int i = 0; i < 4; i++) {
                velocity += ((target - value) * 320 - velocity * 24) * dt / 4;
                value += velocity * dt / 4;
            }
        }
        last = now;
        return value;
    }
}
