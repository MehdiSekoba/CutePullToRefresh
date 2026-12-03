package ir.mehdisekoba.cutepulltorefresh.internal.shader

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import ir.mehdisekoba.cutepulltorefresh.api.CuteClothStyle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin

private const val CREASE_COUNT = 24
private const val TWO_PI = (2.0 * PI).toFloat()

/**
 * All values are passed as lambdas so they are read in the draw/layer phase.
 * Reading an Animatable directly in composition would recompose the whole screen every frame.
 */
internal fun Modifier.clothPinchEffect(
    grabY: () -> Float,
    pinchStrength: () -> Float,
    pullProgress: () -> Float,
    clothStyle: CuteClothStyle
): Modifier = composed {
    val screenDensity = LocalDensity.current.density

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val shader = remember { RuntimeShader(CLOTH_WRINKLE_AGSL) }
        agslCloth(shader, screenDensity, grabY, pinchStrength, pullProgress, clothStyle)
    } else {
        creaseOverlayCloth(screenDensity, grabY, pinchStrength, pullProgress, clothStyle)
    }
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private fun Modifier.agslCloth(
    shader: RuntimeShader,
    screenDensity: Float,
    grabY: () -> Float,
    pinchStrength: () -> Float,
    pullProgress: () -> Float,
    style: CuteClothStyle
): Modifier = graphicsLayer {
    val pinch = pinchStrength()

    if (pinch > 0.001f && size.width > 0f && size.height > 0f) {
        shader.setFloatUniform("resolution", size.width, size.height)
        shader.setFloatUniform("grabPoint", size.width / 2f, grabY())
        shader.setFloatUniform("pinchStrength", pinch)
        shader.setFloatUniform("pullProgress", pullProgress())
        shader.setFloatUniform("density", screenDensity)
        shader.setFloatUniform(
            "shadowColor",
            style.shadowColor.red, style.shadowColor.green, style.shadowColor.blue
        )
        shader.setFloatUniform(
            "highlightColor",
            style.highlightColor.red, style.highlightColor.green, style.highlightColor.blue
        )
        shader.setFloatUniform("shadowIntensity", style.shadowIntensity)
        shader.setFloatUniform("highlightIntensity", style.highlightIntensity)

        renderEffect = RenderEffect
            .createRuntimeShaderEffect(shader, "content")
            .asComposeRenderEffect()
    } else {
        renderEffect = null
    }
}

/**
 * Android 7–12 fallback. The content is NOT captured / warped (a captured bitmap would be a
 * frozen frame while the page moves); only the creases are painted on top of the live content.
 */
private fun Modifier.creaseOverlayCloth(
    screenDensity: Float,
    grabY: () -> Float,
    pinchStrength: () -> Float,
    pullProgress: () -> Float,
    style: CuteClothStyle
): Modifier = drawWithContent {
    drawContent()
    val pinch = pinchStrength()
    if (pinch > 0.005f) {
        drawCreases(
            grab = Offset(size.width / 2f, grabY()),
            pinch = pinch,
            pull = pullProgress(),
            screenDensity = screenDensity,
            style = style
        )
    }
}

private fun DrawScope.drawCreases(
    grab: Offset,
    pinch: Float,
    pull: Float,
    screenDensity: Float,
    style: CuteClothStyle
) {
    val width = size.width
    val reach = width * (0.30f + 0.22f * pinch + 0.50f * pull)
    val steps = 14

    for (k in 0 until CREASE_COUNT) {
        val h1 = hash(k + 1f)
        val h2 = hash(k + 17f)
        val h3 = hash(k + 43f)

        val strength = (0.50f + 0.50f * h2) * pinch * (1f + 0.5f * pull)
        val length = reach * (0.35f + 0.65f * h3)
        val baseAngle = (k + 0.15f + 0.7f * h1) / CREASE_COUNT * TWO_PI - PI.toFloat()
        val startR = width * (0.005f + 0.04f * h2)

        var prev = Offset(
            grab.x + cos(baseAngle) * startR,
            grab.y + sin(baseAngle) * startR
        )

        for (s in 1..steps) {
            val t = s / steps.toFloat()
            val r = startR + (length - startR) * t
            val angle = baseAngle + (h2 - 0.5f) * 0.45f * t
            val point = Offset(grab.x + cos(angle) * r, grab.y + sin(angle) * r)

            val env = smoothstep(0f, 0.15f, t) * (1f - smoothstep(0.55f, 1f, t)) * strength
            val w = screenDensity * (2.6f + 3.6f * h1) * (0.35f + 1.3f * t)

            drawLine(
                color = style.shadowColor.copy(
                    alpha = (env * style.shadowIntensity * 2.2f).coerceIn(0f, 0.38f)
                ),
                start = prev,
                end = point,
                strokeWidth = w,
                cap = StrokeCap.Round
            )

            val flank = Offset(-sin(angle), cos(angle)) * (w * 1.1f)
            drawLine(
                color = style.highlightColor.copy(
                    alpha = (env * style.highlightIntensity * 5f).coerceIn(0f, 0.5f)
                ),
                start = prev + flank,
                end = point + flank,
                strokeWidth = w * 0.8f,
                cap = StrokeCap.Round
            )
            prev = point
        }
    }
}

private fun hash(n: Float): Float {
    val v = sin(n * 127.1f + 311.7f) * 43758.5453f
    return v - floor(v)
}

private fun smoothstep(edge0: Float, edge1: Float, value: Float): Float {
    val t = ((value - edge0) / (edge1 - edge0)).coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
}
