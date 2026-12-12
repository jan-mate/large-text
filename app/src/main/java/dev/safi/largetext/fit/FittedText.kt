package dev.safi.largetext.fit

import androidx.compose.ui.unit.IntSize

private const val PADDING_FRACTION = 0.04f

data class FittedText(val fontSize: Float, val width: Int)

fun TextFitter.fitScaled(text: String, boxSize: IntSize, scale: Float): FittedText {
    val padding = minOf(boxSize.width, boxSize.height) * PADDING_FRACTION
    val width = (boxSize.width - 2 * padding).toInt()
    val height = boxSize.height - 2 * padding
    val scaledWidth = (width * scale).toInt()
    return FittedText(fit(text, width.toFloat(), height) * scaledWidth / width, scaledWidth)
}
