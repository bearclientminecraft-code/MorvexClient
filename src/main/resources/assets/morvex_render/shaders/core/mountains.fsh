#version 150

uniform float Time;
uniform vec2 ScreenSize;
uniform vec4 SkyColor;
uniform vec4 AccentColor;
out vec4 fragColor;

float ridge(vec2 p, float seed) {
    p.x += seed;
    return 0.52 + 0.18 * sin(p.x * 2.4 + seed) + 0.08 * sin(p.x * 6.1 - seed * 1.7);
}

void main() {
    vec2 uv = gl_FragCoord.xy / ScreenSize;
    float horizon = 0.46 + 0.015 * sin(Time * 0.08);
    float back = ridge(uv, 1.2);
    float front = ridge(uv * 1.1, 3.8) - 0.06;
    vec3 sky = mix(SkyColor.rgb, AccentColor.rgb * 0.35, uv.y * 0.7);
    vec3 mountain = mix(AccentColor.rgb * 0.28, vec3(0.015, 0.025, 0.045), uv.y);
    vec3 color = sky;
    if (uv.y > horizon - back * 0.34) color = mix(color, mountain * 1.25, 0.75);
    if (uv.y > horizon - front * 0.30) color = mix(color, mountain * 0.72, 0.95);
    fragColor = vec4(color, 1.0);
}
