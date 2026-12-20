#version 330
#extension GL_ARB_separate_shader_objects : require

uniform sampler2D InSampler;

layout(std140) uniform BlurInfo {
    vec2 HalfPixel; // 0.5 / source size
    float Offset;
    float Pad;
};

layout(location = 0) in vec2 texCoord;
layout(location = 0) out vec4 fragColor;

void main() {
    vec2 hp = HalfPixel * Offset;
    vec4 sum = texture(InSampler, texCoord + vec2(-hp.x * 2.0, 0.0));
    sum += texture(InSampler, texCoord + vec2(-hp.x, hp.y)) * 2.0;
    sum += texture(InSampler, texCoord + vec2(0.0, hp.y * 2.0));
    sum += texture(InSampler, texCoord + vec2(hp.x, hp.y)) * 2.0;
    sum += texture(InSampler, texCoord + vec2(hp.x * 2.0, 0.0));
    sum += texture(InSampler, texCoord + vec2(hp.x, -hp.y)) * 2.0;
    sum += texture(InSampler, texCoord + vec2(0.0, -hp.y * 2.0));
    sum += texture(InSampler, texCoord + vec2(-hp.x, -hp.y)) * 2.0;
    fragColor = vec4(sum.rgb / 12.0, 1.0);
}
