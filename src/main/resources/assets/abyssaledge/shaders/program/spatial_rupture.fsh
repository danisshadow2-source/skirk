#version 150

uniform sampler2D DiffuseSampler;
uniform float Intensity;
uniform float Time;

in vec2 texCoord;
out vec4 fragColor;

vec2 hash(vec2 p) {
    return fract(sin(vec2(dot(p, vec2(127.1, 311.7)), dot(p, vec2(269.5, 183.3)))) * 43758.5453);
}

// ячейки Вороного: x = расстояние до границы (трещина), yz = id осколка
vec3 voronoi(vec2 p) {
    vec2 cell = floor(p), f = fract(p), id = vec2(0.0);
    float a = 8.0, b = 8.0;
    for (int y = -1; y <= 1; y++)
    for (int x = -1; x <= 1; x++) {
        vec2 n = vec2(x, y);
        float d = length(n + hash(cell + n) - f);
        if (d < a) { b = a; a = d; id = cell + n; }
        else if (d < b) b = d;
    }
    return vec3(b - a, id);
}

void main() {
    vec2 fromCenter = texCoord - 0.5;
    vec3 v = voronoi(texCoord * vec2(9.0, 6.0));
    // осколки расползаются, трещины растут от центра
    float reach = smoothstep(Intensity * 1.1, 0.0, length(fromCenter) - 0.05);
    vec2 uv = texCoord + (hash(v.yz) - 0.5) * 0.035 * Intensity * reach;
    vec2 ca = fromCenter * 0.025 * Intensity;

    vec3 color = vec3(texture(DiffuseSampler, uv + ca).r,
                      texture(DiffuseSampler, uv).g,
                      texture(DiffuseSampler, uv - ca).b);
    float crack = (1.0 - smoothstep(0.0, 0.05, v.x)) * reach * step(0.001, Intensity);
    float pulse = 0.85 + 0.15 * sin(Time * 30.0);
    color += vec3(0.45, 0.2, 1.0) * crack * pulse;
    color = mix(color, color * vec3(0.7, 0.55, 1.1), Intensity * dot(fromCenter, fromCenter) * 2.0);
    fragColor = vec4(color, 1.0);
}
