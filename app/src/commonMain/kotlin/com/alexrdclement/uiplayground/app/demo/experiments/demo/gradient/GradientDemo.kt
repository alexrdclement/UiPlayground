package com.alexrdclement.uiplayground.app.demo.experiments.demo.gradient

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.platform.LocalDensity
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.demo.control.enumControl
import com.embarrasdf.palette.theme.components.demo.Demo
import kotlinx.collections.immutable.persistentListOf

@Composable
fun GradientDemo(modifier: Modifier = Modifier) {
    val gradientColors = listOf(
        Color.Red,
        Color.Magenta,
        Color.Blue,
        Color.Cyan,
        Color.Green,
        Color.Yellow,
        Color.Red,
    )

    var currentGradient by remember { mutableStateOf(GradientDemo.RadialSweep) }
    val currentGradientControl = enumControl(
        name = "Demo",
        includeLabel = false,
        values = { GradientDemo.entries },
        selectedValue = { currentGradient },
        onValueChange = { currentGradient = it },
    )

    val meshGradientState = rememberMeshGradientDemoState()

    var widthPx by remember { mutableIntStateOf(0) }
    val widthPxFloat = widthPx.toFloat()

    val infiniteTransition = rememberInfiniteTransition()
    val offset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = widthPxFloat,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 10000,
                easing = LinearEasing,
            ),
            repeatMode = RepeatMode.Restart,
        ),
    )

    Demo(
        controls = when (currentGradient) {
            GradientDemo.Mesh -> persistentListOf<Control>(currentGradientControl)
                .addAll(meshGradientControls(meshGradientState))
            else -> persistentListOf<Control>(currentGradientControl)
        },
        modifier = modifier
            .fillMaxSize(),
    ) {
        val density = LocalDensity.current
        SideEffect(key1 = this@Demo.maxWidth, key2 = density) {
            widthPx = with(density) { this@Demo.maxWidth.toPx().toInt() }
        }

        val baseModifier = Modifier
            .align(Alignment.Center)
        when (currentGradient) {
            GradientDemo.RadialSweep -> Box(
                modifier = baseModifier
                    .aspectRatio(1f)
                    .background(
                        brush = Brush.sweepGradient(
                            colors = gradientColors,
                        ),
                        shape = CircleShape,
                    ),
            )
            GradientDemo.Linear -> Box(
                modifier = baseModifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.linearGradient(
                            colors = gradientColors,
                            start = Offset(offset, offset),
                            end = Offset(offset + widthPxFloat, offset + widthPxFloat),
                            tileMode = TileMode.Repeated,
                        ),
                    ),
            )
            GradientDemo.Mesh -> MeshGradientDemo(
                gradientColors = gradientColors,
                state = meshGradientState,
                modifier = baseModifier
                    .fillMaxSize(),
            )
        }
    }
}

enum class GradientDemo {
    RadialSweep,
    Linear,
    Mesh,
}
