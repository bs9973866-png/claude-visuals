#version 330

uniform sampler2D Sampler0;

in vec2 texCoord;

out vec4 fragColor;

void main() {
    vec2 px = 1.0 / vec2(textureSize(Sampler0, 0));
    vec3 sum = texture(Sampler0, texCoord).rgb * 4.0;
    sum += texture(Sampler0, texCoord + px * vec2(-1.0, -1.0)).rgb;
    sum += texture(Sampler0, texCoord + px * vec2(1.0, -1.0)).rgb;
    sum += texture(Sampler0, texCoord + px * vec2(-1.0, 1.0)).rgb;
    sum += texture(Sampler0, texCoord + px * vec2(1.0, 1.0)).rgb;
    fragColor = vec4(sum / 8.0, 1.0);
}
