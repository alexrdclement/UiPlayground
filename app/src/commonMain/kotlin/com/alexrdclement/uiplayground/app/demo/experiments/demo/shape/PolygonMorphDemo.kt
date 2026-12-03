package com.alexrdclement.uiplayground.app.demo.experiments.demo.shape

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CornerRounding
import androidx.compose.foundation.shape.MorphPolygonShape
import androidx.compose.foundation.shape.PolygonShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.alexrdclement.uiplayground.app.preview.UiPlaygroundPreview
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.demo.control.enumControl
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.components.demo.Demo
import kotlinx.collections.immutable.persistentListOf

enum class PolygonKind {
    Circle,
    Square,
    Pill,
    Triangle,
    RegularPolygon,
    Star,
    PillStar,
}

@Stable
class PolygonMorphDemoState {
    var start by mutableStateOf(PolygonKind.Circle)
    var end by mutableStateOf(PolygonKind.Star)
    var vertices by mutableIntStateOf(6)
    var rounding by mutableFloatStateOf(0.15f)
    var innerRadiusRatio by mutableFloatStateOf(0.6f)
    var progress by mutableFloatStateOf(0.5f)
    var animate by mutableStateOf(true)
    var border by mutableStateOf(true)
}

@Composable
fun rememberPolygonMorphDemoState() = remember { PolygonMorphDemoState() }

@Composable
fun PolygonMorphDemo(
    modifier: Modifier = Modifier,
    state: PolygonMorphDemoState = rememberPolygonMorphDemoState(),
) {
    val infiniteTransition = rememberInfiniteTransition()
    val animatedProgress = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
    )

    val startShape = rememberPolygonShape(kind = state.start, state = state)
    val endShape = rememberPolygonShape(kind = state.end, state = state)
    // progress is read at draw time by the shape, so animating it does not recompose.
    val morph = remember(startShape, endShape) {
        MorphPolygonShape(
            start = startShape,
            end = endShape,
            progress = { if (state.animate) animatedProgress.value else state.progress },
        )
    }

    val fill = Brush.sweepGradient(
        listOf(Color.Magenta, Color.Blue, Color.Cyan, Color.Green, Color.Yellow, Color.Red, Color.Magenta),
    )
    val borderBrush = Brush.linearGradient(
        listOf(PaletteTheme.semantic.color.primary, PaletteTheme.semantic.color.primary.copy(alpha = 0.2f)),
    )

    Demo(
        controls = persistentListOf(
            enumControl(
                name = "Start",
                values = { PolygonKind.entries },
                selectedValue = { state.start },
                onValueChange = { state.start = it },
            ),
            enumControl(
                name = "End",
                values = { PolygonKind.entries },
                selectedValue = { state.end },
                onValueChange = { state.end = it },
            ),
            Control.Slider(
                name = "Vertices / points",
                value = { state.vertices.toFloat() },
                onValueChange = { state.vertices = it.toInt() },
                valueRange = { 3f..12f },
                stepIncrement = 1f,
            ),
            Control.Slider(
                name = "Rounding",
                value = { state.rounding },
                onValueChange = { state.rounding = it },
                valueRange = { 0f..0.5f },
            ),
            Control.Slider(
                name = "Star inner radius",
                value = { state.innerRadiusRatio },
                onValueChange = { state.innerRadiusRatio = it },
                valueRange = { 0.1f..0.9f },
            ),
            Control.Toggle(
                name = "Animate",
                value = { state.animate },
                onValueChange = { state.animate = it },
            ),
            Control.Slider(
                name = "Progress",
                value = { state.progress },
                onValueChange = {
                    state.animate = false
                    state.progress = it
                },
            ),
            Control.Toggle(
                name = "Border",
                value = { state.border },
                onValueChange = { state.border = it },
            ),
        ),
        modifier = modifier.fillMaxSize(),
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth(0.7f)
                .aspectRatio(1f)
                .padding(16.dp)
                .clip(morph)
                .background(fill)
                .then(
                    if (state.border) {
                        Modifier.border(width = 6.dp, brush = borderBrush, shape = morph)
                    } else {
                        Modifier
                    },
                ),
        )
    }
}

@Composable
private fun rememberPolygonShape(
    kind: PolygonKind,
    state: PolygonMorphDemoState,
): PolygonShape {
    val vertices = state.vertices
    val rounding = state.rounding
    val innerRadiusRatio = state.innerRadiusRatio
    return remember(kind, vertices, rounding, innerRadiusRatio) {
        val cornerRounding = CornerRounding.fraction(rounding)
        when (kind) {
            PolygonKind.Circle -> PolygonShape.circle()
            PolygonKind.Square -> PolygonShape.rectangle(cornerRounding)
            PolygonKind.Pill -> PolygonShape.pill()
            PolygonKind.Triangle -> PolygonShape.regularPolygon(numVertices = 3, rounding = cornerRounding)
            PolygonKind.RegularPolygon -> PolygonShape.regularPolygon(numVertices = vertices, rounding = cornerRounding)
            PolygonKind.Star -> PolygonShape.star(
                numPoints = vertices,
                innerRadiusRatio = innerRadiusRatio,
                outerRounding = cornerRounding,
            )
            PolygonKind.PillStar -> PolygonShape.pillStar(
                numPoints = vertices,
                innerRadiusRatio = innerRadiusRatio,
                outerRounding = cornerRounding,
            )
        }
    }
}

@Preview
@Composable
private fun Preview() {
    UiPlaygroundPreview {
        PolygonMorphDemo()
    }
}
