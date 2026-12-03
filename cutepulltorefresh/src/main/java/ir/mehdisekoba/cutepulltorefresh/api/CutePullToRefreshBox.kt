package ir.mehdisekoba.cutepulltorefresh.api

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.IntOffset
import ir.mehdisekoba.cutepulltorefresh.internal.gesture.CutePullNestedScrollConnection
import ir.mehdisekoba.cutepulltorefresh.internal.render.HandOverlayRenderer
import ir.mehdisekoba.cutepulltorefresh.internal.shader.clothPinchEffect
import ir.mehdisekoba.cutepulltorefresh.internal.util.rememberHandSprites
import kotlin.math.roundToInt

@Composable
fun CutePullToRefreshBox(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    config: CutePullToRefreshConfig = CutePullToRefreshDefaults.config(),
    state: CutePullToRefreshState = rememberCutePullToRefreshState(config),
    content: @Composable BoxScope.() -> Unit
) {
    LaunchedEffect(isRefreshing) {
        if (isRefreshing && !state.isRefreshingOrAnimating) {
            state.runCuteRefreshSequence()
        }
    }

    val currentOnRefresh by rememberUpdatedState(onRefresh)
    val currentIsRefreshing by rememberUpdatedState(isRefreshing)

    val nestedScrollConnection = remember(state) {
        CutePullNestedScrollConnection(
            state = state,
            onRefresh = { currentOnRefresh() },
            isRefreshing = { currentIsRefreshing }
        )
    }

    // Decoded off the main thread; preloaded as soon as the box enters composition.
    val sprites by rememberHandSprites(config.handSize)
    val clothStyle = config.clothStyle

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(clothStyle.clothColor)
            .clipToBounds()
            .nestedScroll(nestedScrollConnection)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clothPinchEffect(
                    // creases converge exactly where the fist closes
                    grabY = { sprites?.gripY(state.handOffsetY.value) ?: 0f },
                    pinchStrength = { state.pinchStrength.value },
                    pullProgress = { state.pullUpProgress.value },
                    clothStyle = clothStyle
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(clothStyle.clothColor)
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .offset { IntOffset(0, state.contentOffsetY.value.roundToInt()) },
                content = content
            )
        }

        HandOverlayRenderer(state = state, sprites = sprites)
    }
}
