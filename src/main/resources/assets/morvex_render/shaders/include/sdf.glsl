// Shared SDF helpers. y grows downward (GUI space). Radii order: tl, tr, br, bl.
float morvexRoundBox(vec2 p, vec2 b, vec4 r) {
    vec2 rr = (p.x > 0.0) ? vec2(r.y, r.z) : vec2(r.x, r.w);
    float rad = (p.y > 0.0) ? rr.y : rr.x;
    vec2 q = abs(p) - b + rad;
    return min(max(q.x, q.y), 0.0) + length(max(q, 0.0)) - rad;
}

float morvexCoverage(float d, float aa) {
    return clamp(0.5 - d / aa, 0.0, 1.0);
}
