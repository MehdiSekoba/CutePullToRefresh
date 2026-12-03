
package ir.mehdisekoba.cutepulltorefresh.api

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import ir.mehdisekoba.cutepulltorefresh.model.HandPose
import ir.mehdisekoba.cutepulltorefresh.model.RefreshPhase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

@Stable
class CutePullToRefreshState internal constructor(
    private val scope: CoroutineScope,
    internal val triggerThresholdPx: Float,
    internal val maxPullPx: Float,
    internal val dragMultiplier: Float
) {
    internal val contentOffsetY = Animatable(0f)
    internal val handOffsetY = Animatable(0f)
    internal val handRotation = Animatable(0f)
    internal val handScale = Animatable(1f)
    internal val pinchStrength = Animatable(0f)
    internal val pullUpProgress = Animatable(0f)

    var phase by mutableStateOf(RefreshPhase.IDLE)
        internal set

    internal var handPose by mutableStateOf(HandPose.CENTER)

    // The actual value of the Gesture; independent of the instantaneous value of the Animatable.
    private var dragOffsetPx = 0f

    private var dragJob: Job? = null
    private var settleJob: Job? = null
    private var refreshJob: Job? = null

    internal val currentPullOffset: Float
        get() = dragOffsetPx

    val pullProgress: Float
        get() = (contentOffsetY.value / triggerThresholdPx)
            .coerceIn(0f, 1.5f)

    val isRefreshingOrAnimating: Boolean
        get() = refreshJob?.isActive == true ||
                settleJob?.isActive == true ||
                (phase != RefreshPhase.IDLE && phase != RefreshPhase.PULLING)

    internal fun dispatchScrollDelta(deltaY: Float): Float {
        if (isRefreshingOrAnimating) return 0f

        if (phase != RefreshPhase.IDLE && phase != RefreshPhase.PULLING) {
            return 0f
        }

        val previous = dragOffsetPx
        val next = (previous + deltaY * dragMultiplier)
            .coerceIn(0f, maxPullPx)

        val consumed = (next - previous) / dragMultiplier

        if (next == previous) return 0f

        dragOffsetPx = next
        phase = if (next > 0f) {
            RefreshPhase.PULLING
        } else {
            RefreshPhase.IDLE
        }

        dragJob?.cancel()
        dragJob = scope.launch {
            contentOffsetY.snapTo(next)
            handOffsetY.snapTo(next)

            handPose = HandPose.CENTER
            handRotation.snapTo(0f)
            pinchStrength.snapTo(0f)
        }

        return consumed
    }

    internal fun onRelease(onRefreshTriggered: () -> Unit) {
        if (isRefreshingOrAnimating) return

        dragJob?.cancel()

        if (dragOffsetPx >= triggerThresholdPx) {
            onRefreshTriggered()
            runCuteRefreshSequence()
            return
        }

        dragOffsetPx = 0f
        phase = RefreshPhase.IDLE

        settleJob?.cancel()
        settleJob = scope.launch {
            coroutineScope {
                launch {
                    contentOffsetY.animateTo(
                        0f,
                        spring(stiffness = Spring.StiffnessMediumLow)
                    )
                }
                launch {
                    handOffsetY.animateTo(
                        0f,
                        spring(stiffness = Spring.StiffnessMediumLow)
                    )
                }
            }
        }
    }

    internal fun runCuteRefreshSequence() {
        if (refreshJob?.isActive == true) return

        if (phase != RefreshPhase.IDLE &&
            phase != RefreshPhase.PULLING
        ) {
            return
        }

        dragJob?.cancel()
        settleJob?.cancel()

        phase = RefreshPhase.SEARCHING

        refreshJob = scope.launch {
            try {
                // تثبیت موقعیت شروع انیمیشن
                contentOffsetY.snapTo(dragOffsetPx)
                handOffsetY.snapTo(dragOffsetPx)

                // ۱. قرار گرفتن دست و پارچه روی آستانه
                coroutineScope {
                    launch {
                        contentOffsetY.animateTo(
                            targetValue = triggerThresholdPx,
                            animationSpec = spring(
                                dampingRatio = 0.75f,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        )
                    }
                    launch {
                        handOffsetY.animateTo(
                            targetValue = triggerThresholdPx,
                            animationSpec = spring(
                                dampingRatio = 0.75f,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        )
                    }
                }

                // ۲. حرکت دست به چپ
                delay(120.milliseconds)
                handPose = HandPose.LEFT
                handRotation.animateTo(
                    8f,
                    tween(280, easing = FastOutSlowInEasing)
                )

                delay(180.milliseconds)

                // ۳. برگشت به مرکز
                handPose = HandPose.CENTER
                handRotation.animateTo(
                    0f,
                    tween(200, easing = FastOutSlowInEasing)
                )

                delay(90.milliseconds)

                // ۴. حرکت دست به راست
                handPose = HandPose.RIGHT
                handRotation.animateTo(
                    -8f,
                    tween(280, easing = FastOutSlowInEasing)
                )

                delay(180.milliseconds)

                // ۵. برگشت به مرکز
                handPose = HandPose.CENTER
                handRotation.animateTo(
                    0f,
                    tween(200, easing = FastOutSlowInEasing)
                )

                delay(140.milliseconds)

                // ۶. مشت شدن و گرفتن پارچه
                phase = RefreshPhase.GRABBING
                handPose = HandPose.FIST
                pullUpProgress.snapTo(0f)

                coroutineScope {
                    launch {
                        handScale.animateTo(0.93f, tween(140))
                        handScale.animateTo(1f, tween(140))
                    }
                    launch {
                        handOffsetY.animateTo(
                            triggerThresholdPx + 18f,
                            tween(160, easing = FastOutSlowInEasing)
                        )
                    }
                    launch {
                        pinchStrength.animateTo(
                            1f,
                            tween(220, easing = FastOutSlowInEasing)
                        )
                    }
                }

                delay(80.milliseconds)

                // ۷. کشیدن پارچه به سمت بالا
                phase = RefreshPhase.PULLING_UP
                val pullDuration = 580

                coroutineScope {
                    launch {
                        pullUpProgress.animateTo(
                            1f,
                            tween(
                                pullDuration,
                                easing = LinearOutSlowInEasing
                            )
                        )
                    }
                    launch {
                        handOffsetY.animateTo(
                            0f,
                            tween(
                                pullDuration,
                                easing = FastOutSlowInEasing
                            )
                        )
                    }
                    launch {
                        contentOffsetY.animateTo(
                            0f,
                            tween(
                                pullDuration,
                                easing = FastOutSlowInEasing
                            )
                        )
                    }
                    launch {
                        delay(180.milliseconds)
                        pinchStrength.animateTo(
                            0f,
                            tween(
                                pullDuration - 120,
                                easing = LinearOutSlowInEasing
                            )
                        )
                    }
                }

                pullUpProgress.snapTo(0f)
                dragOffsetPx = 0f
                handPose = HandPose.CENTER
            } finally {
                dragOffsetPx = 0f
                phase = RefreshPhase.IDLE
            }
        }
    }
}

@Composable
fun rememberCutePullToRefreshState(
    config: CutePullToRefreshConfig = CutePullToRefreshDefaults.config()
): CutePullToRefreshState {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    val triggerPx = with(density) {
        config.triggerThreshold.toPx()
    }

    val maxPullPx = with(density) {
        config.maxPullDistance.toPx()
    }

    return remember(
        triggerPx,
        maxPullPx,
        config.dragMultiplier
    ) {
        CutePullToRefreshState(
            scope = scope,
            triggerThresholdPx = triggerPx,
            maxPullPx = maxPullPx,
            dragMultiplier = config.dragMultiplier
        )
    }
}
