#version 330

uniform sampler2D Sampler0;

in vec4 tint;
in vec2 local;
in vec2 halfSize;
in vec3 params;

out vec4 fragColor;

void main() {
    float radius = floor(params.x * 127.0 + 0.5);
    float opacity = params.z;
    vec2 q = abs(local) - halfSize + radius;
    float dist = length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - radius;
    float cover = clamp(0.5 - dist, 0.0, 1.0);
    if (cover <= 0.0) discard;

    // Outward normal of the rounded rectangle.
    vec2 n = q.x > 0.0 || q.y > 0.0 ? normalize(max(q, 0.0) + 0.0001) : (q.x > q.y ? vec2(1.0, 0.0) : vec2(0.0, 1.0));
    n *= vec2(local.x < 0.0 ? -1.0 : 1.0, local.y < 0.0 ? -1.0 : 1.0);

    float inside = -dist;
    float bend = 1.0 - clamp(inside / max(12.0, radius * 1.2), 0.0, 1.0);
    float rim = 1.0 - smoothstep(0.0, 2.2, inside);
    float light = pow(abs(dot(n, normalize(vec2(-0.55, -0.83)))), 2.0);
    float shine = rim * (0.18 + 0.62 * light) + bend * bend * 0.10;

    if (params.y > 0.5) {
        vec2 px = 1.0 / vec2(textureSize(Sampler0, 0));
        // Screen space is y-down, the framebuffer is y-up.
        vec2 uv = gl_FragCoord.xy * px - vec2(n.x, -n.y) * bend * bend * 34.0 * px;
        vec3 sum = texture(Sampler0, uv).rgb;
        for (int i = 0; i < 20; i++) {
            float a = float(i) * 2.39996;
            float r = sqrt((float(i) + 0.5) / 20.0) * 17.0;
            sum += texture(Sampler0, uv + vec2(cos(a), sin(a)) * r * px).rgb;
        }
        vec3 col = sum / 21.0;
        float luma = dot(col, vec3(0.299, 0.587, 0.114));
        col = clamp(mix(vec3(luma), col, 1.55), 0.0, 1.0);
        col = mix(col, tint.rgb, tint.a);
        col += shine + (0.5 - (local.y / max(halfSize.y, 1.0)) * 0.5) * 0.05;
        fragColor = vec4(col, cover * opacity);
    } else {
        vec3 col = tint.rgb + shine + (0.5 - (local.y / max(halfSize.y, 1.0)) * 0.5) * 0.08;
        fragColor = vec4(col, cover * opacity * min(1.0, tint.a + 0.12 + shine));
    }
}
