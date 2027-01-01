#version 330

in vec2 shape;
in vec4 color;

out vec4 fragColor;

void main() {
    // shape runs from -1 to 1 across the quad; a bright core with a wide soft halo.
    float d = min(1.0, length(shape));
    float soft = (1.0 - d) * (1.0 - d);
    float core = smoothstep(0.34, 0.08, d);
    vec3 col = mix(color.rgb, vec3(1.0), core * 0.65);
    fragColor = vec4(col, color.a * min(1.0, soft * 0.9 + core));
}
