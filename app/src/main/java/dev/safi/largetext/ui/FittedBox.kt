package dev.safi.largetext.ui

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntSize
import dev.safi.largetext.fit.BinarySearchTextFitter
import dev.safi.largetext.fit.CachedTextFitter
import dev.safi.largetext.fit.ComposeTextMeasure
import dev.safi.largetext.fit.fitScaled

@Composable
fun FittedBox(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    fitSize: IntSize? = null,
    content: @Composable (fittedStyle: TextStyle, textModifier: Modifier) -> Unit,
) {
    BoxWithConstraints(modifier, contentAlignment = Alignment.Center) {
        val density = LocalDensity.current
        val textMeasurer = rememberTextMeasurer(cacheSize = 0)
        val fitter = remember(style, density) {
            CachedTextFitter(BinarySearchTextFitter(ComposeTextMeasure(textMeasurer, style, density)))
        }
        val boxSize = fitSize ?: IntSize(constraints.maxWidth, constraints.maxHeight)
        val fitted = fitter.fitScaled(text, boxSize, scale = constraints.maxWidth.toFloat() / boxSize.width)
        with(density) {
            content(style.copy(fontSize = fitted.fontSize.toSp()), Modifier.width(fitted.width.toDp()))
        }
    }
}
