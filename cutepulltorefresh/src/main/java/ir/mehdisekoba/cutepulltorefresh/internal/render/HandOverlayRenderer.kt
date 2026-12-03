package ir.mehdisekoba.cutepulltorefresh.internal.render

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import ir.mehdisekoba.cutepulltorefresh.api.CutePullToRefreshState
import ir.mehdisekoba.cutepulltorefresh.internal.util.HandSprites
import kotlin.math.roundToInt

/**
 * Every animated value is read inside offset / graphicsLayer / draw lambdas,
 * so the hand moves without recomposing anything.
 */
@Composable
internal fun BoxScope.HandOverlayRenderer(
    state: CutePullToRefreshState,
    sprites: HandSprites?
) {
    if (sprites == null) return

    val density = LocalDensity.current
    val canvasHeight = with(density) { sprites.maxHeightPx.toDp() }
    val shadowDx = with(density) { 2.dp.toPx() }.roundToInt()
    val shadowDy = with(density) { 5.dp.toPx() }.roundToInt()

    Canvas(
        modifier = Modifier
            .align(Alignment.TopCenter)
            .fillMaxWidth()
            .height(canvasHeight)
            .offset { IntOffset(0, sprites.topY(state.handOffsetY.value).roundToInt()) }
            .graphicsLayer {
                transformOrigin = TransformOrigin(0.5f, 0f)
                rotationZ = state.handRotation.value
                scaleX = state.handScale.value
                scaleY = state.handScale.value
            }
    ) {
        if (state.handOffsetY.value <= 1f) return@Canvas

        val sprite = sprites.sprite(state.handPose)
        val dstSize = IntSize(
            (sprite.image.width * sprites.scale).roundToInt(),
            (sprite.image.height * sprites.scale).roundToInt()
        )
        // Same scale for every pose; wrist centre is pinned to the horizontal centre.
        val x = (size.width / 2f - sprite.anchorX * sprites.scale).roundToInt()

        // Soft contact shadow
        drawImage(
            image = sprite.image,
            dstOffset = IntOffset(x + shadowDx, shadowDy),
            dstSize = dstSize,
            colorFilter = ColorFilter.tint(Color.Black.copy(alpha = 0.08f)),
            filterQuality = FilterQuality.High
        )

        drawImage(
            image = sprite.image,
            dstOffset = IntOffset(x, 0),
            dstSize = dstSize,
            filterQuality = FilterQuality.High
        )
    }
}
