#version 330

layout(std140) uniform Info {
    vec4 info; // time in seconds, width / height
    vec4 colorA;
    vec4 colorB;
};

in vec2 texCoord;

out vec4 fragColor;

float hash(vec2 p) {
    p = fract(p * vec2(123.34, 456.21));
    p += dot(p, p + 45.32);
    return fract(p.x * p.y);
}

float noise(vec2 p) {
    vec2 i = floor(p), f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    return mix(mix(hash(i), hash(i + vec2(1.0, 0.0)), f.x),
            mix(hash(i + vec2(0.0, 1.0)), hash(i + vec2(1.0, 1.0)), f.x), f.y);
}

float fbm(vec2 p) {
    float v = 0.0, a = 0.5;
    for (int i = 0; i < 4; i++) {
        v += a * noise(p);
        p = p * 2.03 + 11.7;
        a *= 0.5;
    }
    return v;
}

// One curtain: a wavy lower edge with rays that fade upwards.
vec3 curtain(vec2 p, float t, float base, float seed, vec3 low, vec3 high) {
    float x = p.x + seed * 7.0;
    float edge = base + (fbm(vec2(x * 0.9 + t * 0.045, seed + t * 0.02)) - 0.5) * 0.42
            + sin(x * 1.7 + t * 0.11) * 0.045;
    float d = p.y - edge;
    float warp = fbm(vec2(x * 2.2 - t * 0.06, p.y * 1.5 + seed));
    float rays = 0.35 + 0.95 * pow(noise(vec2((x + warp * 0.35) * 17.0, t * 0.22 + seed)), 1.6);
    float body = smoothstep(-0.025, 0.02, d) * exp(-max(d, 0.0) * 4.6);
    float band = smoothstep(0.2, 0.75, fbm(vec2(x * 0.75 - t * 0.03, seed * 3.1)));
    vec3 col = mix(low, high, smoothstep(0.0, 0.30, d));
    float halo = exp(-abs(d) * 11.0) * 0.16;
    return col * (body * rays + halo) * (0.35 + band);
}

float ridge(float x, float seed) {
    return fbm(vec2(x * 2.3 + seed, seed)) + 0.35 * noise(vec2(x * 11.0, seed)) * 0.25;
}

void main() {
    float t = info.x, aspect = info.y;
    vec2 uv = texCoord;
    vec2 p = vec2(uv.x * aspect, uv.y);

    vec3 col = mix(vec3(0.055, 0.075, 0.17), vec3(0.008, 0.012, 0.045), smoothstep(0.1, 0.95, uv.y));

    // Stars on a grid, a few of them twinkling.
    vec2 cell = floor(p * 150.0);
    float star = hash(cell);
    if (star > 0.985) {
        vec2 f = fract(p * 150.0) - 0.5;
        float twinkle = 0.6 + 0.4 * sin(t * (1.0 + hash(cell + 3.0) * 2.0) + star * 90.0);
        col += vec3(0.75, 0.82, 1.0) * smoothstep(0.42, 0.0, length(f)) * twinkle * (star - 0.985) * 60.0
                * smoothstep(0.25, 0.6, uv.y);
    }

    vec3 a = colorA.rgb, b = colorB.rgb;
    col += curtain(p, t, 0.50, 1.3, a, b) * 0.95;
    col += curtain(p, t * 1.3, 0.66, 4.8, mix(a, b, 0.45), b) * 0.55;
    col += curtain(p, t * 0.7, 0.40, 9.2, mix(a, vec3(0.1, 0.8, 0.9), 0.5), a) * 0.38;

    // Two mountain ranges and a lake that mirrors the sky.
    float horizon = 0.19;
    float far = horizon + ridge(p.x * 0.75, 3.0) * 0.17;
    float near = horizon - 0.035 + ridge(p.x * 1.1, 17.0) * 0.12;
    if (uv.y < far) col = mix(vec3(0.030, 0.052, 0.105), a * 0.20, smoothstep(far - 0.07, far, uv.y) * 0.55);
    if (uv.y < near) col = mix(vec3(0.008, 0.016, 0.038), a * 0.10, smoothstep(near - 0.04, near, uv.y) * 0.5);
    float shore = horizon - 0.035;
    if (uv.y < shore) {
        float depth = shore - uv.y;
        float ripple = (noise(vec2(p.x * 9.0, depth * 140.0 - t * 0.8)) - 0.5) * depth * 0.22;
        vec2 m = vec2(p.x + ripple, shore + depth * 2.6 + 0.08);
        vec3 mirror = curtain(m, t, 0.50, 1.3, a, b) + curtain(m, t * 1.3, 0.66, 4.8, mix(a, b, 0.45), b) * 0.6;
        float streak = smoothstep(0.55, 0.95, noise(vec2(p.x * 3.0 + ripple * 30.0, depth * 260.0 - t * 1.3)));
        col = vec3(0.008, 0.018, 0.045) + mirror * (0.34 + streak * 0.25) * (1.0 - depth * 3.0);
    }

    col = col / (1.0 + col * 0.35);
    col *= 1.0 - 0.28 * pow(length((uv - 0.5) * vec2(1.1, 1.0)), 2.0);
    col += (hash(uv * 913.0) - 0.5) / 255.0;
    fragColor = vec4(col, 1.0);
}
