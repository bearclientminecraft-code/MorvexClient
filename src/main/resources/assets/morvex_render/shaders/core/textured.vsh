#version 330
#extension GL_ARB_separate_shader_objects : require

#include <minecraft:dynamictransforms.glsl>
#include <minecraft:projection.glsl>

layout(location = 0) in vec3 Position;
layout(location = 1) in vec4 Color;
layout(location = 2) in vec2 UV0;     // texture coordinates
layout(location = 3) in ivec2 UV1;    // half size, 1/8 px
layout(location = 4) in ivec2 UV2;    // local corner position, 1/8 px (signed)
layout(location = 5) in vec3 Normal;  // bytes: corner radius (fraction of min half size, /127), unused, mask flag

layout(location = 0) out vec4 vColor;
layout(location = 1) out vec2 vTex;
layout(location = 2) out vec2 vLocal;
layout(location = 3) flat out vec2 vHalf;
layout(location = 4) flat out vec2 vMask; // x: radius px, y: mask enabled

void main() {
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
    vColor = Color;
    vTex = UV0;
    vHalf = vec2(UV1) / 8.0;
    vLocal = vec2(UV2) / 8.0;
    vMask = vec2(round(Normal.x * 127.0) / 127.0 * min(vHalf.x, vHalf.y), round(Normal.z * 127.0));
}
