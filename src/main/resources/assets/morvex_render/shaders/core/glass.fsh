#version 330
#extension GL_ARB_separate_shader_objects : require

#include <minecraft:dynamictransforms.glsl>
#include <morvex_render:sdf.glsl>

uniform sampler2D Sampler0; // blurred scene

layout(location = 0) in vec4 vColor;
layout(location = 1) in vec2 vLocal;
layout(location = 2) in vec2 vScreenUV;
layout(location = 3) flat in vec2 vHalf;
layout(location = 4) flat in vec4 vRadii;
layout(location = 5) flat in vec4 vParams;
layout(location = 6) flat in vec2 vArc;

layout(location = 0) out vec4 fragColor;

void main() {
    float d = morvexRoundBox(vLocal, vHalf, vRadii);
    float aa = max(fwidth(d), 1e-4);
    float cov = morvexCoverage(d, aa);
    float rim = cov * (1.0 - morvexCoverage(d + 1.0, aa));

    vec3 bg = texture(Sampler0, vScreenUV).rgb;
    vec3 col = mix(bg, vColor.rgb, vColor.a);
    col = mix(col, vec3(1.0), rim * 0.22);

    float outA = cov * ColorModulator.a;
    if (outA <= 0.003) discard;
    fragColor = vec4(col, outA);
}
