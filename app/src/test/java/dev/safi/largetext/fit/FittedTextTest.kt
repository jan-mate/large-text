package dev.safi.largetext.fit

import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.createFontFamilyResolver
import androidx.compose.ui.text.style.TextMotion
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp
import androidx.test.core.app.ApplicationProvider
import io.kotest.property.Arb
import io.kotest.property.PropTestConfig
import io.kotest.property.arbitrary.Codepoint
import io.kotest.property.arbitrary.az
import io.kotest.property.arbitrary.list
import io.kotest.property.arbitrary.map
import io.kotest.property.arbitrary.string
import io.kotest.property.checkAll
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36])
class FittedTextTest {
    private val density = Density(1f)
    private val style = TextStyle(textMotion = TextMotion.Animated)
    private val textMeasurer =
        TextMeasurer(createFontFamilyResolver(ApplicationProvider.getApplicationContext()), density, LayoutDirection.Ltr)
    private val fitter = BinarySearchTextFitter(ComposeTextMeasure(textMeasurer, style, density))
    private val displaySize = IntSize(2412, 1080)

    private fun lineStarts(text: String, fitted: FittedText): List<Int> {
        val layout = textMeasurer.measure(
            text,
            style.copy(fontSize = fitted.fontSize.sp),
            constraints = Constraints(maxWidth = fitted.width),
        )
        return (0 until layout.lineCount).map(layout::getLineStart)
    }

    @Test
    fun scaledTextHasTheSameLineBreaks() = runBlocking<Unit> {
        val sentences = Arb.list(Arb.string(1..10, Codepoint.az()), 1..15).map { it.joinToString(" ") }
        val allowingRareGlyphRounding = PropTestConfig(minSuccess = 297, maxFailure = 3)
        checkAll(300, allowingRareGlyphRounding, sentences) { text ->
            val displayed = fitter.fitScaled(text, displaySize, scale = 1f)
            val preview = fitter.fitScaled(text, displaySize, scale = 1010f / 2412f)
            assertEquals(lineStarts(text, displayed), lineStarts(text, preview))
        }
    }
}
