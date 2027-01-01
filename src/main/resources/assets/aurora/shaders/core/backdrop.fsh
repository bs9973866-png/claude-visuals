#version 330

uniform sampler2D Sampler0;

in vec4 tint;
in vec2 local;
in vec2 halfSize;
in vec3 params;

out vec4 fragColor;

void main() {
    // The interface size arrives with the quad, so the picture fills it exactly.
    vec2 uv = local / (halfSize * 2.0) + 0.5;
    fragColor = vec4(texture(Sampler0, vec2(uv.x, 1.0 - uv.y)).rgb * tint.rgb, tint.a);
}
