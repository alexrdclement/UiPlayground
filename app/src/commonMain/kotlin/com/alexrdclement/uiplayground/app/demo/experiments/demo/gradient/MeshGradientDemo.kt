package com.alexrdclement.uiplayground.app.demo.experiments.demo.gradient

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.paint
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.MeshGradientPainter
import androidx.compose.ui.graphics.MeshGradientScope
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.alexrdclement.uiplayground.app.preview.UiPlaygroundPreview
import com.embarrasdf.palette.components.demo.control.Control
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlin.math.PI
import kotlin.math.sin

@Stable
class MeshGradientDemoState {
    var rows by mutableIntStateOf(3)
    var columns by mutableIntStateOf(3)
    var hasBicubicColor by mutableStateOf(true)
    var animate by mutableStateOf(true)
    var amplitude by mutableFloatStateOf(0.3f)
    var showVertices by mutableStateOf(false)
}

@Composable
fun rememberMeshGradientDemoState() = remember { MeshGradientDemoState() }

fun meshGradientControls(state: MeshGradientDemoState): ImmutableList<Control> = persistentListOf(
    Control.Slider(
        name = "Rows",
        value = { state.rows.toFloat() },
        onValueChange = { state.rows = it.toInt() },
        valueRange = { 1f..8f },
        stepIncrement = 1f,
    ),
    Control.Slider(
        name = "Columns",
        value = { state.columns.toFloat() },
        onValueChange = { state.columns = it.toInt() },
        valueRange = { 1f..8f },
        stepIncrement = 1f,
    ),
    Control.Slider(
        name = "Amplitude",
        value = { state.amplitude },
        onValueChange = { state.amplitude = it },
        valueRange = { 0f..0.6f },
    ),
    Control.Toggle(
        name = "Bicubic color",
        value = { state.hasBicubicColor },
        onValueChange = { state.hasBicubicColor = it },
    ),
    Control.Toggle(
        name = "Animate",
        value = { state.animate },
        onValueChange = { state.animate = it },
    ),
    Control.Toggle(
        name = "Show vertices",
        value = { state.showVertices },
        onValueChange = { state.showVertices = it },
    ),
)

/**
 * Renders the platform [MeshGradientPainter] (Compose 1.12+). Vertex positions are animated by
 * reading [phase] inside the painter's block, which runs during draw, so animation invalidates draw
 * only and never recomposes.
 */
@Composable
fun MeshGradientDemo(
    gradientColors: List<Color>,
    state: MeshGradientDemoState,
    modifier: Modifier = Modifier,
) {
    val infiniteTransition = rememberInfiniteTransition()
    val animatedPhase = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
    )
    // Read inside draw-phase lambdas only, so animation never triggers recomposition.
    val phase = { if (state.animate) animatedPhase.value else 0f }

    val rows = state.rows
    val columns = state.columns
    val painter = remember(rows, columns, state.hasBicubicColor, gradientColors) {
        MeshGradientPainter(
            rows = rows,
            columns = columns,
            hasBicubicColor = state.hasBicubicColor,
        ) {
            setVertices(
                rows = rows,
                columns = columns,
                colors = gradientColors,
                phase = phase(),
                amplitude = state.amplitude,
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .paint(painter = painter, contentScale = ContentScale.FillBounds)
            .drawWithContent {
                drawContent()
                if (!state.showVertices) return@drawWithContent
                for (row in 0..rows) {
                    for (column in 0..columns) {
                        val position = vertexPosition(
                            row = row,
                            column = column,
                            rows = rows,
                            columns = columns,
                            phase = phase(),
                            amplitude = state.amplitude,
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 4.dp.toPx(),
                            center = Offset(position.x * size.width, position.y * size.height),
                        )
                    }
                }
            },
    )
}

private fun MeshGradientScope.setVertices(
    rows: Int,
    columns: Int,
    colors: List<Color>,
    phase: Float,
    amplitude: Float,
) {
    for (row in 0..rows) {
        for (column in 0..columns) {
            setVertex(
                row = row,
                column = column,
                position = vertexPosition(row, column, rows, columns, phase, amplitude),
                color = colors[(row + column) % colors.size],
            )
        }
    }
}

/**
 * Normalized vertex position. Edge vertices stay pinned to their edge so the gradient always fills
 * its bounds; interior vertices drift on a sine wave offset by their grid position.
 */
private fun vertexPosition(
    row: Int,
    column: Int,
    rows: Int,
    columns: Int,
    phase: Float,
    amplitude: Float,
): Offset {
    val baseX = column / columns.toFloat()
    val baseY = row / rows.toFloat()
    val angle = 2 * PI * phase
    val dx = if (column == 0 || column == columns) {
        0f
    } else {
        (sin(angle + row * 1.3 + column * 0.7) * amplitude / columns).toFloat()
    }
    val dy = if (row == 0 || row == rows) {
        0f
    } else {
        (sin(angle + row * 0.9 + column * 1.7 + PI / 2) * amplitude / rows).toFloat()
    }
    return Offset(baseX + dx, baseY + dy)
}

@Preview
@Composable
private fun Preview() {
    UiPlaygroundPreview {
        MeshGradientDemo(
            gradientColors = listOf(Color.Red, Color.Blue, Color.Green),
            state = rememberMeshGradientDemoState(),
        )
    }
}
