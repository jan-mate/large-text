package dev.safi.largetext.ui.editor

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.systemGestureExclusion
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.toRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.toSize
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import dev.safi.largetext.data.AppFont
import dev.safi.largetext.data.DisplayColors
import dev.safi.largetext.data.RotationMode
import dev.safi.largetext.ui.display.DisplaySurface
import dev.safi.largetext.ui.display.rememberDisplaySize
import dev.safi.largetext.ui.display.textColor
import dev.safi.largetext.ui.OutlineGrey

private const val PLACEHOLDER = "Type here"
private const val CLEAR = "Clear"
private const val DISPLAY = "Display"
private val PreviewMargin = 12.dp
private val ButtonGap = 12.dp
private val ButtonPadding = 4.dp

@Composable
fun EditorScreen(
    text: TextFieldValue,
    font: AppFont,
    colors: DisplayColors,
    rotation: RotationMode,
    onTextChange: (TextFieldValue) -> Unit,
    onClear: () -> Unit,
    onDisplay: () -> Unit,
    onResume: () -> Unit,
    controls: @Composable () -> Unit,
) {
    val focusRequester = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        focusRequester.requestFocus()
        keyboard?.show()
        onResume()
    }
    val displaySize = rememberDisplaySize(rotation)
    val previewMargin = with(LocalDensity.current) { PreviewMargin.toPx() }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            Modifier.safeDrawingPadding().imePadding().padding(top = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(Modifier.weight(1f).fillMaxWidth().padding(horizontal = PreviewMargin), contentAlignment = Alignment.Center) {
                Box(
                    Modifier
                        .aspectRatio(displaySize.width.toFloat() / displaySize.height)
                        .border(1.dp, OutlineGrey)
                        .systemGestureExclusion { it.size.toSize().toRect().inflate(previewMargin) },
                ) {
                    val selectionColors = TextSelectionColors(colors.textColor, colors.textColor.copy(alpha = 0.3f))
                    CompositionLocalProvider(LocalTextSelectionColors provides selectionColors) {
                        DisplaySurface(text.text.ifEmpty { PLACEHOLDER }, font, colors, fitSize = displaySize) { style, textModifier ->
                            BasicTextField(
                                value = text,
                                onValueChange = onTextChange,
                                textStyle = style,
                                cursorBrush = SolidColor(colors.textColor),
                                decorationBox = { field ->
                                    Box(contentAlignment = Alignment.Center) {
                                        if (text.text.isEmpty()) Text(PLACEHOLDER, style = style.copy(color = colors.textColor.copy(alpha = 0.3f)))
                                        field()
                                    }
                                },
                                modifier = textModifier
                                    .focusRequester(focusRequester)
                                    .onPreviewKeyEvent {
                                        val shiftEnter = it.key == Key.Enter && it.isShiftPressed
                                        if (shiftEnter && it.type == KeyEventType.KeyDown) onDisplay()
                                        shiftEnter
                                    },
                            )
                        }
                    }
                }
            }
            Row(
                Modifier.fillMaxWidth().height(72.dp).padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                controls()
                MainButtons(onClear, onDisplay, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun MainButtons(onClear: () -> Unit, onDisplay: () -> Unit, modifier: Modifier) {
    BoxWithConstraints(modifier, contentAlignment = Alignment.CenterEnd) {
        val textMeasurer = rememberTextMeasurer()
        val largestStyle = MaterialTheme.typography.labelLarge.copy(fontSize = 32.sp)
        val textWidth = listOf(CLEAR, DISPLAY).sumOf { textMeasurer.measure(it, largestStyle).size.width }
        val availableWidth = with(LocalDensity.current) { (maxWidth - ButtonGap - ButtonPadding * 4).toPx() }
        val fontSize = largestStyle.fontSize * minOf(1f, availableWidth / textWidth)
        Row(horizontalArrangement = Arrangement.spacedBy(ButtonGap)) {
            BigTextButton(CLEAR, fontSize, onClear)
            BigTextButton(DISPLAY, fontSize, onDisplay)
        }
    }
}

@Composable
private fun BigTextButton(label: String, fontSize: TextUnit, onClick: () -> Unit) {
    TextButton(
        onClick = onClick,
        shape = RectangleShape,
        colors = ButtonDefaults.textButtonColors(contentColor = Color.White),
        contentPadding = PaddingValues(horizontal = ButtonPadding),
        modifier = Modifier.fillMaxHeight(),
    ) {
        Text(label, fontSize = fontSize, softWrap = false)
    }
}
