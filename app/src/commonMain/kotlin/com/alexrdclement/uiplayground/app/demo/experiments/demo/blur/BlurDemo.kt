package com.alexrdclement.uiplayground.app.demo.experiments.demo.blur

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.LinearGradientShader
import androidx.compose.ui.graphics.blur.BlurRadiusSpec
import androidx.compose.ui.graphics.blur.BlurStop
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import com.alexrdclement.uiplayground.app.preview.UiPlaygroundPreview
import com.embarrasdf.palette.components.core.Text
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.demo.control.enumControl
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.components.demo.Demo
import kotlinx.collections.immutable.persistentListOf

private const val LinearSharpUntil = 0.5f
private const val LinearMidpoint = 0.75f
private const val SpotlightCoreEnd = 0.4f
private const val SpotlightRampEnd = 0.6f

enum class BlurSpecType {
    Uniform,
    VerticalGradient,
    HorizontalGradient,
    LinearGradient,
    RadialGradient,
    RadialStops,
    Shader,
}

enum class BlurEdge(val treatment: BlurredEdgeTreatment) {
    Rectangle(BlurredEdgeTreatment.Rectangle),
    Unbounded(BlurredEdgeTreatment.Unbounded),
}

@Stable
class BlurDemoState {
    var specType by mutableStateOf(BlurSpecType.RadialGradient)
    var edge by mutableStateOf(BlurEdge.Rectangle)
    var startRadius by mutableFloatStateOf(0f)
    var endRadius by mutableFloatStateOf(24f)

    /** Fraction of the layer's min dimension at which the radial gradient reaches [endRadius]. */
    var fallOff by mutableFloatStateOf(0.5f)
    var alpha by mutableFloatStateOf(1f)

    /** Radial gradient center in layer pixels, or null for the layer center. */
    var center by mutableStateOf<Offset?>(null)
    var animate by mutableStateOf(false)
    var showGuides by mutableStateOf(true)

    val isRadial: Boolean
        get() = specType == BlurSpecType.RadialGradient || specType == BlurSpecType.RadialStops
}

@Composable
fun rememberBlurDemoState() = remember { BlurDemoState() }

@Composable
fun BlurDemo(
    modifier: Modifier = Modifier,
    state: BlurDemoState = rememberBlurDemoState(),
) {
    val infiniteTransition = rememberInfiniteTransition()
    val animatedPhase = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
    )
    // Only read inside layer/draw-phase lambdas so the animation never recomposes.
    val phase = { if (state.animate) animatedPhase.value else 1f }

    Demo(
        controls = blurControls(state),
        modifier = modifier.fillMaxSize(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(state) {
                    detectTapGestures { state.center = it }
                }
                .pointerInput(state) {
                    detectDragGestures(
                        onDragStart = { state.center = it },
                    ) { change, _ ->
                        state.center = change.position
                    }
                },
        ) {
            BlurSubject(
                modifier = Modifier
                    .fillMaxSize()
                    .blur {
                        // Runs in the graphics layer block: state reads here update the layer
                        // without recomposition.
                        blurRadiusSpec = state.toBlurRadiusSpec(
                            size = size,
                            phase = phase(),
                            center = state.center?.let { DpOffset(x = it.x.toDp(), y = it.y.toDp()) },
                        )
                        edgeTreatment = state.edge.treatment
                        alpha = state.alpha
                    },
            )

            if (state.showGuides && state.isRadial) {
                RadialGuides(
                    state = state,
                    phase = phase,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            if (!isProgressiveBlurSupported) {
                Text(
                    text = "BlurRadiusSpec blurs render unblurred on this platform " +
                        "(Android 13+ only; Compose Multiplatform CMP-10799).",
                    style = PaletteTheme.component.core.text.labelMedium,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(PaletteTheme.semantic.color.surface.copy(alpha = 0.85f))
                        .padding(8.dp),
                )
            }
        }
    }
}

private fun BlurDemoState.toBlurRadiusSpec(
    size: DpSize,
    phase: Float,
    center: DpOffset?,
): BlurRadiusSpec {
    val start = startRadius.dp
    val end = (endRadius * if (isRadial || specType == BlurSpecType.Shader) 1f else phase).dp
    val fallOffRadius = (min(a = size.width, b = size.height) * fallOff * if (isRadial) 0.5f + phase / 2f else 1f)
        .coerceAtLeast(1.dp)
    val radialCenter = center ?: DpOffset.Unspecified
    return when (specType) {
        BlurSpecType.Uniform -> BlurRadiusSpec.uniform(end)
        BlurSpecType.VerticalGradient -> BlurRadiusSpec.verticalGradient(startRadius = start, endRadius = end)
        BlurSpecType.HorizontalGradient -> BlurRadiusSpec.horizontalGradient(startRadius = start, endRadius = end)
        BlurSpecType.LinearGradient -> BlurRadiusSpec.linearGradient(
            start = DpOffset.Zero,
            end = DpOffset(x = size.width, y = size.height),
            stops = listOf(
                BlurStop(fraction = 0f, radius = start),
                BlurStop(fraction = LinearSharpUntil, radius = start),
                BlurStop(fraction = LinearMidpoint, radius = (start + end) / 2),
                BlurStop(fraction = 1f, radius = end),
            ),
        )
        BlurSpecType.RadialGradient -> BlurRadiusSpec.radialGradient(
            startRadius = start,
            endRadius = end,
            center = radialCenter,
            fallOffRadius = fallOffRadius,
        )
        // Spotlight: sharp core, quick ramp, then plateau at the end radius.
        BlurSpecType.RadialStops -> BlurRadiusSpec.radialGradient(
            stops = listOf(
                BlurStop(fraction = 0f, radius = start),
                BlurStop(fraction = SpotlightCoreEnd, radius = start),
                BlurStop(fraction = SpotlightRampEnd, radius = end),
                BlurStop(fraction = 1f, radius = end),
            ),
            center = radialCenter,
            fallOffRadius = fallOffRadius,
        )
        // A sharp vertical band sweeps across the layer. The mask's alpha scales the max radius:
        // opaque = fully blurred, transparent = sharp. The block receives the layer size in px.
        BlurSpecType.Shader -> BlurRadiusSpec.shader(end) { layerSize ->
            val bandCenter = layerSize.width * phase
            val bandHalfWidth = layerSize.width * 0.2f
            LinearGradientShader(
                from = Offset(bandCenter - bandHalfWidth, 0f),
                to = Offset(bandCenter + bandHalfWidth, 0f),
                colors = listOf(Color.Black, Color.Transparent, Color.Black),
            )
        }
    }
}

private fun blurControls(state: BlurDemoState) = persistentListOf(
    enumControl(
        name = "Spec",
        values = { BlurSpecType.entries },
        selectedValue = { state.specType },
        onValueChange = { state.specType = it },
    ),
    enumControl(
        name = "Edge treatment",
        values = { BlurEdge.entries },
        selectedValue = { state.edge },
        onValueChange = { state.edge = it },
    ),
    Control.Slider(
        name = "Start radius",
        value = { state.startRadius },
        onValueChange = { state.startRadius = it },
        valueRange = { 0f..64f },
    ),
    Control.Slider(
        name = "End radius",
        value = { state.endRadius },
        onValueChange = { state.endRadius = it },
        valueRange = { 0f..64f },
    ),
    Control.Slider(
        name = "Radial falloff",
        value = { state.fallOff },
        onValueChange = { state.fallOff = it },
        valueRange = { 0.05f..1f },
    ),
    Control.Slider(
        name = "Alpha",
        value = { state.alpha },
        onValueChange = { state.alpha = it },
    ),
    Control.Toggle(
        name = "Animate",
        value = { state.animate },
        onValueChange = { state.animate = it },
    ),
    Control.Toggle(
        name = "Show radial guides",
        value = { state.showGuides },
        onValueChange = { state.showGuides = it },
    ),
    Control.Button(
        name = "Recenter",
        onClick = { state.center = null },
    ),
)

@Composable
private fun RadialGuides(
    state: BlurDemoState,
    phase: () -> Float,
    modifier: Modifier = Modifier,
) {
    val color = PaletteTheme.semantic.color.primary
    Canvas(modifier = modifier) {
        val center = state.center ?: this.center
        val fallOffRadius = size.minDimension * state.fallOff * (0.5f + phase() / 2f)
        val stroke = Stroke(width = 1.dp.toPx())
        drawCircle(color = color, radius = fallOffRadius, center = center, style = stroke)
        if (state.specType == BlurSpecType.RadialStops) {
            drawCircle(color = color, radius = fallOffRadius * SpotlightCoreEnd, center = center, style = stroke)
            drawCircle(color = color, radius = fallOffRadius * SpotlightRampEnd, center = center, style = stroke)
        }
        drawCircle(color = color, radius = 4.dp.toPx(), center = center)
    }
}

/** High-frequency content so blur differences are easy to see. */
@Composable
private fun BlurSubject(modifier: Modifier = Modifier) {
    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cells = 12
            val cellSize = size.minDimension / cells
            val columns = (size.width / cellSize).toInt() + 1
            val rows = (size.height / cellSize).toInt() + 1
            for (row in 0 until rows) {
                for (column in 0 until columns) {
                    val hue = ((row * 7 + column * 13) % 36) * 10f
                    val lightness = if ((row + column) % 2 == 0) 0.85f else 0.55f
                    drawRect(
                        color = Color.hsl(hue = hue, saturation = 0.7f, lightness = lightness),
                        topLeft = Offset(column * cellSize, row * cellSize),
                        size = Size(cellSize, cellSize),
                    )
                }
            }
        }
        Column(
            verticalArrangement = Arrangement.SpaceEvenly,
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxSize(),
        ) {
            repeat(5) {
                Text(
                    text = "Progressive blur",
                    style = PaletteTheme.component.core.text.headline,
                )
            }
        }
    }
}

@Preview
@Composable
private fun Preview() {
    UiPlaygroundPreview {
        BlurDemo()
    }
}
