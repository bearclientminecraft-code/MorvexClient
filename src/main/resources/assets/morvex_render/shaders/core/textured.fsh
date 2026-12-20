#version 330
#extension GL_ARB_separate_shader_objects : require

#include <minecraft:dynamictransforms.glsl>
#include <morvex_render:sdf.glsl>

uniform sampler2D Sampler0;

layout(location = 0) in vec4 vColor;
layout(location = 1) in vec2 vTex;
layout(location = 2) in vec2 vLocal;
layout(location = 3) flat in vec2 vHalf;
layout(location = 4) flat in vec2 vMask;

layout(location = 0) out vec4 fragColor;

void main() {
    vec4 tex = texture(Sampler0, vTex);
    float d = morvexRoundBox(vLocal, vHalf, vec4(vMask.x));
    float m = vMask.y > 0.5 ? morvexCoverage(d, max(fwidth(d), 1e-4)) : 1.0;
    vec4 c = tex * vColor;
    c.a *= m;
    c *= ColorModulator;
    if (c.a <= 0.003) discard;
    fragColor = c;
}
