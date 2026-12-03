
package ir.mehdisekoba.cutepulltorefresh.internal.gesture

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.unit.Velocity
import ir.mehdisekoba.cutepulltorefresh.api.CutePullToRefreshState

internal class CutePullNestedScrollConnection(
    private val state: CutePullToRefreshState,
    private val onRefresh: () -> Unit,
    private val isRefreshing: () -> Boolean
) : NestedScrollConnection {

    override fun onPreScroll(
        available: Offset,
        source: NestedScrollSource
    ): Offset {
        if (isRefreshing()) return Offset.Zero
        if (source != NestedScrollSource.UserInput) return Offset.Zero

        //When the finger moves back upward, the tension within the component itself should be released first.
        if (available.y < 0f && state.currentPullOffset > 0f) {
            val consumedY = state.dispatchScrollDelta(available.y)
            return Offset(x = 0f, y = consumedY)
        }

        return Offset.Zero
    }

    override fun onPostScroll(
        consumed: Offset,
        available: Offset,
        source: NestedScrollSource
    ): Offset {
        if (isRefreshing()) return Offset.Zero
        if (source != NestedScrollSource.UserInput) return Offset.Zero
// Only the vertical scroll not consumed by the internal content is captured
        if (available.y > 0f) {
            val consumedY = state.dispatchScrollDelta(available.y)
            return Offset(x = 0f, y = consumedY)
        }

        return Offset.Zero
    }

    override suspend fun onPreFling(
        available: Velocity
    ): Velocity {
        if (isRefreshing()) return Velocity.Zero

        if (state.currentPullOffset > 0f) {
            state.onRelease(onRefresh)

            // Only vertical speed is consumed
            return Velocity(
                x = 0f,
                y = available.y
            )
        }

        return Velocity.Zero
    }
}
