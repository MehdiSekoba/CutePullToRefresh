package ir.mehdisekoba.cutepulltorefresh.internal.shader

import org.intellij.lang.annotations.Language

/**
 * AGSL cloth shader.
 *
 * Instead of a dense "star" of identical spokes (which looks like a pinwheel) the folds are
 * a set of thin, tapered, slightly curved creases. Each crease has its own random angle, length
 * and width, and is shaded with a dark core plus a lit/shadowed flank, like pinched fabric.
 * The content itself is only gathered gently towards the fist (no tangential swirl), so text
 * and cards never get rotated.
 */
@Language("AGSL")
internal const val CLOTH_WRINKLE_AGSL = """
    uniform shader content;

    uniform float2 resolution;
    uniform float2 grabPoint;

    uniform float pinchStrength;
    uniform float pullProgress;
    uniform float density;

    uniform float3 shadowColor;
    uniform float3 highlightColor;
    uniform float shadowIntensity;
    uniform float highlightIntensity;

    const float PI = 3.14159265;
    const float TWO_PI = 6.2831853;
    const float CREASES = 24.0;

    float hash(float n) {
        return fract(sin(n * 127.1 + 311.7) * 43758.5453);
    }

    half4 main(float2 fragCoord) {
        if (pinchStrength <= 0.001) {
            return content.eval(fragCoord);
        }

        float2 d = fragCoord - grabPoint;
        float r = length(d);
        float2 dir = r > 0.5 ? d / r : float2(0.0, 1.0);

        float width = resolution.x;
        float reach = width * (0.30 + 0.22 * pinchStrength + 0.50 * pullProgress);

        float angle = atan(d.y, d.x);
        float base = floor((angle + PI) / TWO_PI * CREASES);

        float shadow = 0.0;
        float light = 0.0;

        // Every pixel only needs to look at the crease of its own angular slot
        // and the two neighbours.
        for (int j = -1; j <= 1; j++) {
            float k = base + float(j);
            float kw = mod(k + CREASES, CREASES);

            float h1 = hash(kw + 1.0);
            float h2 = hash(kw + 17.0);
            float h3 = hash(kw + 43.0);

            float strength = 0.50 + 0.50 * h2;
            float len = reach * (0.35 + 0.65 * h3);
            float t = clamp(r / len, 0.0, 1.0);

            // Crease direction, slightly bent along its length.
            float centerAngle = (k + 0.15 + 0.7 * h1) / CREASES * TWO_PI - PI;
            centerAngle += (h2 - 0.5) * 0.45 * t;

            float da = angle - centerAngle;
            da -= TWO_PI * floor((da + PI) / TWO_PI);

            // Distance across the crease in pixels; width grows along the crease.
            float across = da * r;
            float w = density * (2.6 + 3.6 * h1) * (0.35 + 1.3 * t);
            float x = across / w;
            float g = exp(-x * x);

            // Fade in away from the fist, taper at the far end.
            float dirBias = mix(0.45, 1.0, smoothstep(-0.7, 0.5, sin(centerAngle)));
            float startR = width * (0.005 + 0.04 * h2);
            float env = smoothstep(startR, startR + 0.05 * width, r) *
                        (1.0 - smoothstep(0.55, 1.0, t)) *
                        strength * dirBias * pinchStrength * (1.0 + 0.5 * pullProgress);

            // Shade the flanks of the crease from a top-left light.
            float2 nrm = float2(-sin(centerAngle), cos(centerAngle));
            float lit = dot(nrm, float2(-0.55, -0.83));
            float grad = -2.0 * x * g;
            float ridge = -grad * lit * 1.3;

            shadow += (g * 0.30 + max(-ridge, 0.0) * 0.6) * env;
            light += max(ridge, 0.0) * env;
        }

        // Soft darkening where the fabric is bunched up around the fist.
        float ambientR = width * (0.50 + 0.25 * pullProgress);
        float ambient = 1.0 - smoothstep(0.0, ambientR, r);
        shadow += ambient * ambient * 0.45 * pinchStrength;

        // Gentle gathering of the content towards the fist.
        float gather = density *
                       (4.0 + 8.0 * pullProgress) *
                       pinchStrength *
                       exp(-r / (width * 0.45));

        float2 warped = clamp(
            fragCoord + dir * gather,
            float2(0.0),
            resolution - float2(1.0)
        );

        half4 baseColor = content.eval(warped);

        float s = clamp(shadow * shadowIntensity * 2.2, 0.0, 0.38);
        float h = clamp(light * highlightIntensity * 5.0, 0.0, 0.5);

        half3 rgb = mix(baseColor.rgb, half3(shadowColor), half(s));
        rgb = mix(rgb, half3(highlightColor), half(h));

        return half4(rgb, baseColor.a);
    }
"""
