package com.alexrdclement.uiplayground.app.demo.experiments.demo.visibility

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.CapturedAnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.alexrdclement.uiplayground.app.preview.UiPlaygroundPreview
import com.embarrasdf.palette.components.core.Text
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.demo.control.enumControl
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.components.demo.Demo
import kotlinx.collections.immutable.persistentListOf

enum class VisibilityTransition {
    Fade,
    Scale,
    Slide,
    ExpandShrink,
}

@Stable
class CapturedVisibilityDemoState {
    var visible by mutableStateOf(true)

    /** Clear the content's backing data as soon as it is hidden, as a ViewModel commonly would. */
    var clearDataOnHide by mutableStateOf(true)
    var transition by mutableStateOf(VisibilityTransition.Scale)
    var durationMillis by mutableFloatStateOf(1200f)

    var item by mutableStateOf<String?>("Item 1")
        private set
    private var itemCount = 1

    fun toggle() {
        visible = !visible
        if (visible) {
            itemCount++
            item = "Item $itemCount"
        } else if (clearDataOnHide) {
            item = null
        }
    }
}

@Composable
fun rememberCapturedVisibilityDemoState() = remember { CapturedVisibilityDemoState() }

@Composable
fun CapturedVisibilityDemo(
    modifier: Modifier = Modifier,
    state: CapturedVisibilityDemoState = rememberCapturedVisibilityDemoState(),
) {
    val duration = state.durationMillis.toInt()
    val enter = state.transition.enter(duration)
    val exit = state.transition.exit(duration)

    Demo(
        controls = persistentListOf(
            Control.Button(
                name = "Toggle visibility",
                onClick = state::toggle,
            ),
            Control.Toggle(
                name = "Clear data on hide",
                value = { state.clearDataOnHide },
                onValueChange = { state.clearDataOnHide = it },
            ),
            enumControl(
                name = "Transition",
                values = { VisibilityTransition.entries },
                selectedValue = { state.transition },
                onValueChange = { state.transition = it },
            ),
            Control.Slider(
                name = "Duration",
                value = { state.durationMillis },
                onValueChange = { state.durationMillis = it },
                valueRange = { 100f..3000f },
            ),
        ),
        modifier = modifier.fillMaxSize(),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
        ) {
            Panel(
                title = "AnimatedVisibility",
                subtitle = "Exit renders live content",
                modifier = Modifier.weight(1f),
            ) {
                AnimatedVisibility(
                    visible = state.visible,
                    enter = enter,
                    exit = exit,
                ) {
                    VisibilityContent(item = state.item)
                }
            }
            Panel(
                title = "CapturedAnimatedVisibility",
                subtitle = "Exit animates the last captured frame",
                modifier = Modifier.weight(1f),
            ) {
                CapturedAnimatedVisibility(
                    visible = state.visible,
                    enter = enter,
                    exit = exit,
                ) {
                    VisibilityContent(item = state.item)
                }
            }
        }
    }
}

@Composable
private fun Panel(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier.fillMaxHeight(),
    ) {
        Text(text = title, style = PaletteTheme.component.core.text.titleSmall)
        Text(text = subtitle, style = PaletteTheme.component.core.text.bodySmall)
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .border(width = 1.dp, color = PaletteTheme.semantic.color.outline),
        ) {
            content()
        }
    }
}

/**
 * Content whose data can disappear mid-exit and which changes every frame, so the difference
 * between live and captured exits is visible.
 */
@Composable
private fun VisibilityContent(
    item: String?,
    modifier: Modifier = Modifier,
) {
    var frames by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            withFrameMillis { frames++ }
        }
    }
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .background(if (item == null) Color.Red.copy(alpha = 0.6f) else Color(0xFF3F51B5))
            .padding(24.dp),
    ) {
        Text(
            text = item ?: "data cleared",
            style = PaletteTheme.component.core.text.titleMedium,
        )
        Text(
            text = "frame $frames",
            style = PaletteTheme.component.core.text.labelMedium,
        )
    }
}

private fun VisibilityTransition.enter(durationMillis: Int): EnterTransition = when (this) {
    VisibilityTransition.Fade -> fadeIn(tween(durationMillis))
    VisibilityTransition.Scale -> fadeIn(tween(durationMillis)) + scaleIn(tween(durationMillis))
    VisibilityTransition.Slide -> slideInHorizontally(tween(durationMillis)) { -it }
    VisibilityTransition.ExpandShrink -> expandVertically(tween(durationMillis)) + fadeIn(tween(durationMillis))
}

private fun VisibilityTransition.exit(durationMillis: Int): ExitTransition = when (this) {
    VisibilityTransition.Fade -> fadeOut(tween(durationMillis))
    VisibilityTransition.Scale -> fadeOut(tween(durationMillis)) + scaleOut(tween(durationMillis))
    VisibilityTransition.Slide -> slideOutHorizontally(tween(durationMillis)) { it }
    VisibilityTransition.ExpandShrink -> shrinkVertically(tween(durationMillis)) + fadeOut(tween(durationMillis))
}

@Preview
@Composable
private fun Preview() {
    UiPlaygroundPreview {
        CapturedVisibilityDemo()
    }
}
