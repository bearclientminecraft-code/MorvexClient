#version 330
#extension GL_ARB_separate_shader_objects : require

#include <minecraft:dynamictransforms.glsl>
#include <minecraft:projection.glsl>

// Vertex layout: ENTITY (POSITION_COLOR_TEX_LIGHTMAP_NORMAL), repurposed (see VertexCodec.java).
layout(location = 0) in vec3 Position;
layout(location = 1) in vec4 Color;
layout(location = 2) in vec2 UV0;     // local position relative to shape center, GUI px (unrotated)
layout(location = 3) in ivec2 UV1;    // half size, 1/8 px
layout(location = 4) in ivec2 UV2;    // corner radii (4 bytes) or arc start/sweep (2 x u16)
layout(location = 5) in vec3 Normal;  // bytes: edge width (1/4 px), softness (1/2 px), mode

layout(location = 0) out vec4 vColor;
layout(location = 1) out vec2 vLocal;
layout(location = 2) out vec2 vScreenUV;
layout(location = 3) flat out vec2 vHalf;
layout(location = 4) flat out vec4 vRadii;
layout(location = 5) flat out vec4 vParams;
layout(location = 6) flat out vec2 vArc;

void main() {
    vec4 clip = ProjMat * ModelViewMat * vec4(Position, 1.0);
    gl_Position = clip;
    vScreenUV = clip.xy / clip.w * 0.5 + 0.5;
    vColor = Color;
    vLocal = UV0;
    vHalf = vec2(UV1) / 8.0;

    int lo = UV2.x & 0xFFFF;
    int hi = UV2.y & 0xFFFF;
    float maxR = min(vHalf.x, vHalf.y);
    vRadii = vec4(float(lo & 0xFF), float((lo >> 8) & 0xFF), float(hi & 0xFF), float((hi >> 8) & 0xFF)) / 255.0 * maxR;
    vArc = vec2(float(lo), float(hi)) * (6.28318530718 / 65535.0);
    vParams = vec4(round(Normal.x * 127.0) * 0.25, round(Normal.y * 127.0) * 0.5, round(Normal.z * 127.0), 0.0);
}
