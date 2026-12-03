package ir.mehdisekoba.cutepulltorefresh.internal.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ir.mehdisekoba.cutepulltorefresh.R
import ir.mehdisekoba.cutepulltorefresh.model.HandPose
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.min

/** Decode at half resolution: 4 full-size sprites would cost ~25 MB of heap. */
private const val SAMPLE_SIZE = 2

/**
 * Wrist width (px) of the bundled full-resolution sprites. All four poses were exported at the
 * same scale, so ONE factor is used for every pose. (Normalising each pose to the same height,
 * as before, blew up hand_left / hand_right by 25-45 %.)
 */
private const val SOURCE_WRIST_PX = 540f

private const val WRIST_ROW_OFFSET = 10
private const val WRIST_ROW_COUNT = 10
private const val FIST_GRIP_FRACTION = 0.80f

private val HandBleed = 12.dp

internal class HandSprite(
    val image: ImageBitmap,
    /** Horizontal position of the wrist centre inside [image], in decoded pixels. */
    val anchorX: Float
)

@Immutable
internal class HandSprites(
    private val sprites: Map<HandPose, HandSprite>,
    /** Screen pixels per decoded sprite pixel. */
    val scale: Float,
    private val bleedPx: Float
) {
    fun sprite(pose: HandPose): HandSprite = sprites.getValue(pose)

    private val referenceHeightPx = sprite(HandPose.CENTER).image.height * scale

    val maxHeightPx: Float = sprites.values.maxOf { it.image.height * scale }

    /** Top edge of the sprite; the wrist always stays above the screen edge. */
    fun topY(handOffsetY: Float): Float =
        -referenceHeightPx +
                (handOffsetY * 0.92f).coerceAtMost(referenceHeightPx - bleedPx)

    /** Point where the fingers close on the cloth: creases converge here. */
    fun gripY(handOffsetY: Float): Float =
        topY(handOffsetY) + sprite(HandPose.FIST).image.height * scale * FIST_GRIP_FRACTION
}

@Composable
internal fun rememberHandSprites(wristWidth: Dp): State<HandSprites?> {
    val context = LocalContext.current
    val density = LocalDensity.current
    val wristPx = with(density) { wristWidth.toPx() }
    val bleedPx = with(density) { HandBleed.toPx() }

    val decoded = produceState<Map<HandPose, HandSprite>?>(null, context) {
        value = withContext(Dispatchers.Default) {
            mapOf(
                HandPose.CENTER to decodeSprite(context, R.drawable.hand_center),
                HandPose.LEFT to decodeSprite(context, R.drawable.hand_left),
                HandPose.RIGHT to decodeSprite(context, R.drawable.hand_right),
                HandPose.FIST to decodeSprite(context, R.drawable.hand_fist)
            )
        }
    }

    return produceState<HandSprites?>(null, decoded.value, wristPx, bleedPx) {
        value = decoded.value?.let {
            HandSprites(
                sprites = it,
                scale = wristPx / (SOURCE_WRIST_PX / SAMPLE_SIZE),
                bleedPx = bleedPx
            )
        }
    }
}

private fun decodeSprite(context: Context, @DrawableRes resId: Int): HandSprite {
    val options = BitmapFactory.Options().apply {
        inScaled = false            // do NOT let the system upscale by screen density
        inSampleSize = SAMPLE_SIZE
        inPreferredConfig = Bitmap.Config.ARGB_8888
    }

    val raw = requireNotNull(
        BitmapFactory.decodeResource(context.resources, resId, options)
    ) { "Unable to decode hand drawable resource: $resId" }

    val width = raw.width
    val height = raw.height
    val pixels = IntArray(width * height)
    raw.getPixels(pixels, 0, width, 0, 0, width, height)

    var left = width
    var top = height
    var right = -1
    var bottom = -1

    for (y in 0 until height) {
        for (x in 0 until width) {
            if ((pixels[y * width + x] ushr 24) > 8) {
                if (x < left) left = x
                if (x > right) right = x
                if (y < top) top = y
                if (y > bottom) bottom = y
            }
        }
    }

    if (right < left || bottom < top) {
        left = 0; top = 0; right = width - 1; bottom = height - 1
    }

    // Wrist centre = centre of the visible run a few rows below the top edge.
    var sum = 0f
    var count = 0
    val rowStart = min(top + WRIST_ROW_OFFSET, bottom)
    val rowEnd = min(rowStart + WRIST_ROW_COUNT, bottom)
    for (y in rowStart..rowEnd) {
        var minX = -1
        var maxX = -1
        for (x in left..right) {
            if ((pixels[y * width + x] ushr 24) > 8) {
                if (minX < 0) minX = x
                maxX = x
            }
        }
        if (minX >= 0) {
            sum += (minX + maxX) / 2f - left
            count++
        }
    }
    val anchorX = if (count > 0) sum / count else (right - left) / 2f

    val cropped = Bitmap.createBitmap(raw, left, top, right - left + 1, bottom - top + 1)
    if (cropped !== raw) raw.recycle()

    return HandSprite(cropped.asImageBitmap(), anchorX)
}
