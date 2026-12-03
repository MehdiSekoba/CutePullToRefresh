
package ir.mehdisekoba.cutepulltorefresh.api

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class CuteClothStyle(
    val clothColor: Color = Color(0xFFF6F6F6),
    val shadowColor: Color = Color(0xFF000000),
    val highlightColor: Color = Color(0xFFFFFFFF),
    val shadowIntensity: Float = 0.18f,
    val highlightIntensity: Float = 0.08f
) {
    init {
        require(shadowIntensity.isFinite() && shadowIntensity in 0f..1f) {
            "shadowIntensity must be between 0 and 1"
        }

        require(highlightIntensity.isFinite() && highlightIntensity in 0f..1f) {
            "highlightIntensity must be between 0 and 1"
        }
    }
}

@Immutable
data class CutePullToRefreshConfig(
    val clothStyle: CuteClothStyle = CuteClothStyle(),
    val triggerThreshold: Dp = 155.dp,
    val maxPullDistance: Dp = 220.dp,
    val dragMultiplier: Float = 0.55f,
    /** Wrist width of the hand. Every pose is scaled with the same factor. */
    val handSize: Dp = 36.dp
) {
    init {
        require(triggerThreshold.value.isFinite() && triggerThreshold.value > 0f) {
            "triggerThreshold must be greater than zero"
        }

        require(maxPullDistance.value.isFinite() &&
                maxPullDistance >= triggerThreshold
        ) {
            "maxPullDistance must be greater than or equal to triggerThreshold"
        }

        require(dragMultiplier.isFinite() && dragMultiplier in 0.1f..1f) {
            "dragMultiplier must be between 0.1 and 1"
        }

        require(handSize.value.isFinite() && handSize.value > 0f) {
            "handSize must be greater than zero"
        }
    }
}

object CutePullToRefreshDefaults {

    fun clothStyle(
        clothColor: Color = Color(0xFFF6F6F6),
        shadowColor: Color = Color(0xFF000000),
        highlightColor: Color = Color(0xFFFFFFFF),
        shadowIntensity: Float = 0.18f,
        highlightIntensity: Float = 0.08f
    ): CuteClothStyle {
        return CuteClothStyle(
            clothColor = clothColor,
            shadowColor = shadowColor,
            highlightColor = highlightColor,
            shadowIntensity = shadowIntensity,
            highlightIntensity = highlightIntensity
        )
    }

    fun config(
        clothStyle: CuteClothStyle = clothStyle(),
        triggerThreshold: Dp = 155.dp,
        maxPullDistance: Dp = 220.dp,
        dragMultiplier: Float = 0.55f,
        handSize: Dp = 36.dp
    ): CutePullToRefreshConfig {
        return CutePullToRefreshConfig(
            clothStyle = clothStyle,
            triggerThreshold = triggerThreshold,
            maxPullDistance = maxPullDistance,
            dragMultiplier = dragMultiplier,
            handSize = handSize
        )
    }
}
