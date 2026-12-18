package com.dinesh.arc.ui.news

import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.withInfiniteAnimationFrameMillis
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import com.dinesh.arc.ui.theme.LocalPulseColors

// AGSL (Android Graphics Shading Language) fluid flowy mesh shader
private const val MESH_DRIFT_AGSL = """
uniform float2 u_resolution;
uniform float u_time;
uniform float u_colorCount;

uniform float3 u_color0;
uniform float3 u_color1;
uniform float3 u_color2;
uniform float3 u_color3;
uniform float3 u_color4;
uniform float3 u_color5;
uniform float3 u_color6;
uniform float3 u_color7;

uniform float4 u_shape;      // scale, intensity, paramA, warp
uniform float4 u_surface;    // detail, contrast, brightness, saturation
uniform float4 u_finish;     // hue, vignette, blur, grain
uniform float4 u_transform;  // seed, rotation, drift, OKLab toggle
uniform float4 u_space;      // offset.xy, pointer.xy
uniform float4 u_cursor;

float3 getColor(int idx) {
    if (idx == 0) return u_color0;
    if (idx == 1) return u_color1;
    if (idx == 2) return u_color2;
    if (idx == 3) return u_color3;
    if (idx == 4) return u_color4;
    if (idx == 5) return u_color5;
    if (idx == 6) return u_color6;
    return u_color7;
}

float hash21(float2 p) {
    p = fract(p * float2(234.34, 435.345));
    p += dot(p, p + 34.23);
    return fract(p.x * p.y);
}

float grainHash(float2 p) {
    float3 p3 = fract(float3(p.xyx) * 0.1031);
    p3 += dot(p3, p3.yzx + 33.33);
    return fract((p3.x + p3.y) * p3.z);
}

float noise(float2 p) {
    float2 i = floor(p);
    float2 f = fract(p);
    float2 u = f * f * (3.0 - 2.0 * f);
    return mix(
        mix(hash21(i), hash21(i + float2(1.0, 0.0)), u.x),
        mix(hash21(i + float2(0.0, 1.0)), hash21(i + float2(1.0, 1.0)), u.x),
        u.y
    );
}

float fbm(float2 p) {
    float v = 0.0;
    float a = 0.5;
    for (int i = 0; i < 5; i++) {
        v += a * noise(p);
        p = p * 2.03 + float2(17.0, 9.2);
        a *= 0.5;
    }
    return v;
}

float3 srgbToLinear(float3 c) {
    return mix(c / 12.92, pow((c + 0.055) / 1.055, float3(2.4)), step(float3(0.04045), c));
}

float3 linearToSrgb(float3 c) {
    return mix(c * 12.92, 1.055 * pow(max(c, float3(0.0)), float3(1.0 / 2.4)) - 0.055, step(float3(0.0031308), c));
}

float3 linToOklab(float3 c) {
    float l = 0.4122214708 * c.r + 0.5363325363 * c.g + 0.0514459929 * c.b;
    float m = 0.2119034982 * c.r + 0.6806995451 * c.g + 0.1073969566 * c.b;
    float s = 0.0883024619 * c.r + 0.2817188376 * c.g + 0.6299787005 * c.b;
    l = pow(max(l, 0.0), 1.0 / 3.0);
    m = pow(max(m, 0.0), 1.0 / 3.0);
    s = pow(max(s, 0.0), 1.0 / 3.0);
    return float3(
        0.2104542553 * l + 0.7936177850 * m - 0.0040720468 * s,
        1.9779984951 * l - 2.4285922050 * m + 0.4505937099 * s,
        0.0259040371 * l + 0.7827717662 * m - 0.8086757660 * s
    );
}

float3 oklabToLin(float3 c) {
    float l = c.x + 0.3963377774 * c.y + 0.2158037573 * c.z;
    float m = c.x - 0.1055613458 * c.y - 0.0638541728 * c.z;
    float s = c.x - 0.0894841775 * c.y - 1.2914855480 * c.z;
    l = l * l * l; m = m * m * m; s = s * s * s;
    return float3(
        4.0767416621 * l - 3.3077115913 * m + 0.2309699292 * s,
        -1.2684380046 * l + 2.6097574011 * m - 0.3413193965 * s,
        -0.0041960863 * l - 0.7034186147 * m + 1.7076147010 * s
    );
}

float3 mixColour(float3 a, float3 b, float t) {
    if (u_transform.w > 0.5) {
        float3 la = linToOklab(srgbToLinear(a));
        float3 lb = linToOklab(srgbToLinear(b));
        return clamp(linearToSrgb(oklabToLin(mix(la, lb, t))), 0.0, 1.0);
    }
    return mix(a, b, t);
}

float3 hueRotate(float3 col, float a) {
    float3x3 toYIQ = float3x3(
        0.299, 0.596, 0.211,
        0.587, -0.274, -0.523,
        0.114, -0.322, 0.312
    );
    float3x3 toRGB = float3x3(
        1.0, 1.0, 1.0,
        0.956, -0.272, -1.106,
        0.621, -0.647, 1.703
    );
    float3 yiq = toYIQ * col;
    float ca = cos(a);
    float sa = sin(a);
    yiq = float3(yiq.x, yiq.y * ca - yiq.z * sa, yiq.y * sa + yiq.z * ca);
    return toRGB * yiq;
}

float3 shade(float2 uv, float2 p, float t) {
    float3 acc = getColor(0) * 0.18;
    float total = 0.18;
    float u_intensity = u_shape.y;
    float u_seed = u_transform.x;
    for (int i = 0; i < 8; i++) {
        if (float(i) >= u_colorCount) break;
        float fi = float(i);
        float2 c = float2(
            sin(t * (0.24 + fi * 0.08) + fi * 2.4 + u_seed),
            cos(t * (0.19 + fi * 0.09) + fi * 1.7)
        ) * (0.50 + u_intensity * 0.38);
        // Softer Gaussian falloff for blurry, silky dispersion
        float w = exp(-dot(p - c, p - c) * 2.2);
        acc += getColor(i) * w;
        total += w;
    }
    return acc / total;
}

half4 main(float2 fragCoord) {
    float2 uv = fragCoord / u_resolution;
    float2 screenUv = uv;
    float minRes = min(u_resolution.x, u_resolution.y);
    float2 p = (fragCoord - 0.5 * u_resolution) / minRes;

    float u_scale = u_shape.x;
    float u_warp = u_shape.w;
    float u_detail = u_surface.x;
    float u_contrast = u_surface.y;
    float u_brightness = u_surface.z;
    float u_saturation = u_surface.w;
    float u_hue = u_finish.x;
    float u_vignette = u_finish.y;
    float u_blur = u_finish.z;
    float u_grain = u_finish.w;
    float u_seed = u_transform.x;
    float u_rotate = u_transform.y;
    float u_drift = u_transform.z;
    float2 u_offset = u_space.xy;
    float2 u_mouse = u_space.zw;
    float u_cursorPresence = u_cursor.x;
    float u_cursorEffect = u_cursor.y;
    float u_cursorStrength = u_cursor.z;
    float u_cursorRadius = u_cursor.w;
    float u_timeVal = u_time;

    // Interactive pointer / cursor distortion
    if (u_cursorPresence > 0.001) {
        float2 cursor = (0.5 * u_mouse * u_resolution) / minRes;
        float2 cursorDelta = p - cursor;
        if (u_cursorEffect < 0.5) {
            p += cursor * u_cursorPresence * u_cursorStrength * 0.55;
        } else {
            float cursorDistance = length(cursorDelta);
            float2 cursorDirection = cursorDelta / max(cursorDistance, 0.0001);
            float cursorMask = u_cursorPresence * (1.0 - smoothstep(0.0, u_cursorRadius, cursorDistance));
            if (u_cursorEffect < 1.5) {
                p -= cursorDirection * cursorMask * u_cursorStrength * 0.24;
            } else if (u_cursorEffect < 2.5) {
                float cursorAngle = cursorMask * u_cursorStrength * 2.2;
                float cc = cos(cursorAngle);
                float cs = sin(cursorAngle);
                p = cursor + float2x2(cc, -cs, cs, cc) * cursorDelta;
            } else if (u_cursorEffect < 3.5) {
                float ripple = sin(cursorDistance / max(u_cursorRadius, 0.001) * 18.0 - u_timeVal * 5.0);
                p -= cursorDirection * ripple * cursorMask * u_cursorStrength * 0.07;
            }
        }
    }

    uv = p * minRes / u_resolution + 0.5;
    p *= u_scale;

    if (abs(u_rotate) > 0.0001) {
        float cr = cos(u_rotate);
        float sr = sin(u_rotate);
        float2x2 rot = float2x2(cr, -sr, sr, cr);
        p = rot * p;
    }
    p += u_offset;

    if (u_drift > 0.0001) {
        p += u_drift * float2(sin(u_timeVal * 0.36 + p.y * 0.28), cos(u_timeVal * 0.28 + p.x * 0.28));
    }

    if (u_warp > 0.0) {
        p += u_warp * (float2(
            fbm(p * u_detail + u_seed + float2(u_timeVal * 0.10, u_timeVal * 0.08)),
            fbm(p * u_detail + float2(5.2, 1.3) + float2(-u_timeVal * 0.08, u_timeVal * 0.10))
        ) - 0.5);
    }

    float3 col;
    if (u_blur > 0.0) {
        float e = u_blur;
        float pe = e * u_scale;
        float2 uvE = float2(e) * minRes / u_resolution;
        col  = shade(uv, p, u_timeVal) * 0.24;
        col += shade(uv + float2(uvE.x, 0.0), p + float2(pe, 0.0), u_timeVal) * 0.13;
        col += shade(uv - float2(uvE.x, 0.0), p - float2(pe, 0.0), u_timeVal) * 0.13;
        col += shade(uv + float2(0.0, uvE.y), p + float2(0.0, pe), u_timeVal) * 0.13;
        col += shade(uv - float2(0.0, uvE.y), p - float2(0.0, pe), u_timeVal) * 0.13;
        col += shade(uv + float2(uvE.x * 0.7, uvE.y * 0.7), p + float2(pe * 0.7, pe * 0.7), u_timeVal) * 0.06;
        col += shade(uv - float2(uvE.x * 0.7, uvE.y * 0.7), p - float2(pe * 0.7, pe * 0.7), u_timeVal) * 0.06;
        col += shade(uv + float2(-uvE.x * 0.7, uvE.y * 0.7), p + float2(-pe * 0.7, pe * 0.7), u_timeVal) * 0.06;
        col += shade(uv + float2(uvE.x * 0.7, -uvE.y * 0.7), p + float2(pe * 0.7, -pe * 0.7), u_timeVal) * 0.06;
    } else {
        col = shade(uv, p, u_timeVal);
    }

    if (abs(u_contrast - 1.0) > 0.0001) {
        col = (col - 0.5) * u_contrast + 0.5;
    }
    if (abs(u_saturation - 1.0) > 0.0001) {
        float luma = dot(col, float3(0.299, 0.587, 0.114));
        col = mix(float3(luma), col, u_saturation);
    }
    if (abs(u_hue) > 0.0001) {
        col = hueRotate(col, u_hue);
    }
    if (abs(u_brightness) > 0.0001) {
        col += u_brightness;
    }
    if (u_vignette > 0.0001) {
        float vd = length(screenUv - 0.5) * 1.41421356;
        col *= 1.0 - u_vignette * smoothstep(0.35, 1.0, vd);
    }
    if (u_grain > 0.0001) {
        col += (grainHash(fragCoord + float2(u_seed * 17.0, u_seed * 31.0)) - 0.5) * u_grain;
    }

    return half4(clamp(col, 0.0, 1.0), 1.0);
}
"""

@Composable
fun MeshDriftShaderBackground(
    modifier: Modifier = Modifier
) {
    val colors = LocalPulseColors.current
    val isLight = colors.background.luminance() > 0.5f

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        NativeMeshDriftShader(
            isLight = isLight,
            modifier = modifier
        )
    } else {
        val fallbackColors = if (isLight) {
            listOf(
                Color(0xFF24619E),
                Color(0xFF2E84C7),
                Color(0xFF61CCF0),
                Color(0xFFE0F5FF)
            )
        } else {
            listOf(
                Color(0xFF031C26),
                Color(0xFF1B6CA8),
                Color(0xFF5AD2F4),
                Color(0xFF031C26)
            )
        }
        Box(
            modifier = modifier.background(
                Brush.linearGradient(fallbackColors)
            )
        )
    }
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
@Composable
private fun NativeMeshDriftShader(
    isLight: Boolean,
    modifier: Modifier = Modifier
) {
    val shader = remember { RuntimeShader(MESH_DRIFT_AGSL) }
    var elapsedSec by remember { mutableFloatStateOf(0f) }

    var targetPointerX by remember { mutableFloatStateOf(0f) }
    var targetPointerY by remember { mutableFloatStateOf(0f) }
    var targetPresence by remember { mutableFloatStateOf(0f) }

    var currentPointerX by remember { mutableFloatStateOf(0f) }
    var currentPointerY by remember { mutableFloatStateOf(0f) }
    var currentPresence by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        val startNano = System.nanoTime()
        var lastNano = startNano
        while (true) {
            withInfiniteAnimationFrameMillis { frameTimeMs ->
                val nowNano = System.nanoTime()
                val dt = ((nowNano - lastNano) / 1_000_000_000f).coerceIn(0f, 0.1f)
                lastNano = nowNano
                elapsedSec = (nowNano - startNano) / 1_000_000_000f

                val follow = 1f - kotlin.math.exp(-12f * dt)
                currentPointerX += (targetPointerX - currentPointerX) * follow
                currentPointerY += (targetPointerY - currentPointerY) * follow
                currentPresence += (targetPresence - currentPresence) * follow
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    targetPointerX = (down.position.x / size.width) * 2f - 1f
                    targetPointerY = -((down.position.y / size.height) * 2f - 1f)
                    targetPresence = 1f

                    do {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull()
                        if (change != null && change.pressed) {
                            targetPointerX = (change.position.x / size.width) * 2f - 1f
                            targetPointerY = -((change.position.y / size.height) * 2f - 1f)
                        }
                    } while (event.changes.any { it.pressed })

                    targetPresence = 0f
                }
            }
            .drawWithCache {
                // Gentle, graceful pace (1.35f)
                val time = elapsedSec * -1.35f
                shader.setFloatUniform("u_resolution", size.width, size.height)
                shader.setFloatUniform("u_time", time)
                shader.setFloatUniform("u_colorCount", 4f)

                if (isLight) {
                    // Clearly visible blue/cyan gradient:
                    shader.setFloatUniform("u_color0", 0.140f, 0.380f, 0.620f) // #24619E ocean blue
                    shader.setFloatUniform("u_color1", 0.180f, 0.520f, 0.780f) // #2E84C7 sky blue
                    shader.setFloatUniform("u_color2", 0.380f, 0.800f, 0.940f) // #61CCF0 bright cyan
                    shader.setFloatUniform("u_color3", 0.880f, 0.960f, 1.000f) // #E0F5FF luminous ice
                    shader.setFloatUniform("u_color4", 0.880f, 0.960f, 1.000f)
                    shader.setFloatUniform("u_color5", 0.880f, 0.960f, 1.000f)
                    shader.setFloatUniform("u_color6", 0.880f, 0.960f, 1.000f)
                    shader.setFloatUniform("u_color7", 0.880f, 0.960f, 1.000f)

                    // Shape: scale, intensity, paramA, warp
                    shader.setFloatUniform("u_shape", 1.250f, 0.620f, 0.670f, 0.240f)
                    // Surface: detail, contrast, brightness, saturation
                    shader.setFloatUniform("u_surface", 2.000f, 1.040f, 0.000f, 0.940f)
                    // Finish: hue, vignette, blur (increased blur to 0.048f), grain
                    shader.setFloatUniform("u_finish", 0.000f, 0.100f, 0.048f, 0.040f)
                    // Transform: seed, rotation, drift, OKLab toggle
                    shader.setFloatUniform("u_transform", 5069.0f, 2.7227f, 0.240f, 0.0f)
                } else {
                    // Refined dark palette:
                    shader.setFloatUniform("u_color0", 0.012f, 0.110f, 0.150f)
                    shader.setFloatUniform("u_color1", 0.106f, 0.424f, 0.659f)
                    shader.setFloatUniform("u_color2", 0.353f, 0.824f, 0.957f)
                    shader.setFloatUniform("u_color3", 0.918f, 0.976f, 1.000f)
                    shader.setFloatUniform("u_color4", 0.918f, 0.976f, 1.000f)
                    shader.setFloatUniform("u_color5", 0.918f, 0.976f, 1.000f)
                    shader.setFloatUniform("u_color6", 0.918f, 0.976f, 1.000f)
                    shader.setFloatUniform("u_color7", 0.918f, 0.976f, 1.000f)

                    // Shape: scale, intensity, paramA, warp
                    shader.setFloatUniform("u_shape", 1.250f, 0.640f, 0.670f, 0.250f)
                    // Surface: detail, contrast, brightness, saturation
                    shader.setFloatUniform("u_surface", 2.000f, 1.080f, 0.000f, 1.000f)
                    // Finish: hue, vignette, blur (increased blur to 0.052f), grain
                    shader.setFloatUniform("u_finish", 0.000f, 0.140f, 0.052f, 0.060f)
                    // Transform: seed, rotation, drift, OKLab toggle
                    shader.setFloatUniform("u_transform", 5069.0f, 2.7227f, 0.250f, 0.0f)
                }

                // Space uniforms: offsetX, offsetY, mouseX, mouseY
                shader.setFloatUniform("u_space", 0.090f, 0.150f, currentPointerX, currentPointerY)
                // Cursor uniforms: presence, effect, strength, radius
                shader.setFloatUniform("u_cursor", currentPresence, 2.0f, 0.730f, 0.365f)

                val brush = ShaderBrush(shader)
                onDrawBehind {
                    drawRect(brush)
                }
            }
    )
}
