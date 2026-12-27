package dev.claude.visuals.render;

/** Frame-rate independent exponential smoothing. */
public final class Anim {
    public float value;
    private long last;

    public Anim() {}

    public Anim(float start) {
        value = start;
    }

    public float to(float target, float speed) {
        long now = System.nanoTime();
        float dt = last == 0 ? 0.016f : Math.min(0.1f, (now - last) / 1e9f);
        last = now;
        value += (target - value) * (1f - (float) Math.exp(-speed * dt));
        if (Math.abs(target - value) < 0.001f) value = target;
        return value;
    }

    public void snap(float v) {
        value = v;
        last = 0;
    }
}
