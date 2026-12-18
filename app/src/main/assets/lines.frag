#extension GL_OES_standard_derivatives : enable
#ifdef GL_FRAGMENT_PRECISION_HIGH
precision highp float;
#else
precision mediump float;
#endif
uniform vec2 resolution;
uniform float time, intro, blur, lift;
uniform vec3 COLOR_ACCENT, tap;
uniform float warp, angle, halo, vig, ripple, shake, phase, seed, pulse;
uniform vec2 shift;
uniform float pump, punch, bglow, who, mirror, terrain, grain, dash, night;
uniform float speed, zoom, count, every, bold, thin, boldA, thinA, glow;
uniform vec3 COLOR_BG, COLOR_PRIMARY, COLOR_SECONDARY, COLOR_TERTIARY;
const mat2 ROT = mat2(0.80, 0.60, -0.60, 0.80);
float hash(vec2 p) {
    vec3 p3 = fract(vec3(p.xyx) * 0.1031);
    p3 += dot(p3, p3.yzx + 33.33);
    return fract((p3.x + p3.y) * p3.z);
}
float noise(vec2 p) {
    vec2 i = floor(p), f = fract(p);
    vec2 u = f * f * f * (f * (f * 6.0 - 15.0) + 10.0);
    return mix(mix(hash(i), hash(i + vec2(1.0, 0.0)), u.x),
               mix(hash(i + vec2(0.0, 1.0)), hash(i + vec2(1.0)), u.x), u.y);
}
float fbm2(vec2 p) {
    float v = 0.5 * noise(p);
    p = ROT * p * 2.0 + 7.3;
    return (v + 0.25 * noise(p)) / 0.75;
}
float fbm4(vec2 p) {
    float v = 0.0, a = 0.5;
    for (int i = 0; i < 4; i++) { v += a * noise(p); p = ROT * p * 2.0 + 7.3; a *= 0.5; }
    return v / 0.9375;
}
void main() {
    float ease = 1.0 - pow(1.0 - intro, 3.0);
    vec2 uv = (gl_FragCoord.xy - 0.5 * resolution) / resolution.y;
    if (mirror > 0.5) uv.x = abs(uv.x);
    float t = time * speed;
    vec2 p = uv * zoom * (1.0 + 0.25 * (1.0 - ease) + 0.12 * blur - punch) + t * 0.447 * vec2(cos(radians(angle)), sin(radians(angle))) + 3.0 + shift + seed * vec2(7.7, 3.1);
    vec2 q = vec2(fbm2(p + t * 0.3), fbm2(p + vec2(5.2, 1.3) - t * 0.25));
    float v = fbm4(p + warp * q) * count;
    float ring = (length(gl_FragCoord.xy - tap.xy) / resolution.y - tap.z * 0.7) * 16.0;
    v += exp(-ring * ring) * (1.0 - tap.z) * ripple;
    float level = floor(v + 0.5);
    float w = max(length(vec2(dFdx(v), dFdy(v))), 0.002);
    float idx = step(mod(level, every), 0.5);
    float wt = who < 0.5 ? idx : (who < 1.5 ? 1.0 : 1.0 - idx);
    float thick = min(mix(thin, bold, idx) * (1.0 + pump * wt), 0.30 / w);
    // widen the line edges to defocus them, more strongly near the crease
    float near = 1.0 - abs(gl_FragCoord.x / resolution.x - 0.5);
    float soft = 0.9 + min(blur * (0.4 + near) * 70.0, 0.45 / w);
    float line = 1.0 - smoothstep(thick - soft, thick + soft,
        abs((v - level) / w + wt * min(shake, 0.2 / w) * sin(dot(uv, vec2(38.0, 53.0)) + phase)));
    line *= 1.0 - 0.3 * blur;
    line *= 1.0 - dash * step(0.5, fract(dot(uv, vec2(9.0, 13.0)) * 2.0 + level * 0.37));
    float x = abs(gl_FragCoord.x / resolution.x - 0.5) * 2.0;
    float front = ease * 1.3;
    float reveal = 1.0 - smoothstep(front - 0.25, front, x);
    float g = (x - front + 0.12) * 7.0;
    float wave = exp(-g * g) * (1.0 - intro);
    // bright lines shade from one song color into another across the screen
    vec3 bold_c = mix(COLOR_PRIMARY, COLOR_ACCENT, smoothstep(-0.35, 0.35, uv.y + uv.x * 0.4));
    vec3 lc = mix(mix(COLOR_SECONDARY, bold_c, idx), COLOR_TERTIARY, wave);
    vec3 base = mix(COLOR_BG, mix(COLOR_SECONDARY, COLOR_ACCENT, 0.5) * 0.35, terrain * v / count);
    vec3 col = mix(base, lc, line * mix(mix(thinA, max(thinA, 0.8), lift * glow), mix(boldA, 1.0, lift * glow), idx) * reveal) + COLOR_TERTIARY * wave * 0.18;
    float crease = (gl_FragCoord.x / resolution.x - 0.5) * 5.0;
    col += COLOR_TERTIARY * exp(-crease * crease) * blur * 0.10;
    float aura = exp(-abs(v - level) / w / (bold * 3.0)) * idx * reveal;
    col += bold_c * aura * (halo * 0.55 + pulse * 0.3 + bglow * 0.8);
    col = mix(col, COLOR_BG, vig * smoothstep(0.25, 0.85, length(uv)));
    col += (hash(gl_FragCoord.xy + fract(time) * 100.0) - 0.5) * grain * 0.12;
    col *= 1.0 - night;
    float dither = fract(52.9829189 * fract(dot(gl_FragCoord.xy, vec2(0.06711056, 0.00583715))));
    gl_FragColor = vec4(col + (dither - 0.5) / 255.0, 1.0);
}
