package com.alexrdclement.uiplayground.app.demo.experiments

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.alexrdclement.uiplayground.app.demo.DemoTopBar
import com.alexrdclement.uiplayground.app.demo.experiments.demo.blur.BlurDemo
import com.alexrdclement.uiplayground.app.demo.experiments.demo.gradient.GradientDemo
import com.alexrdclement.uiplayground.app.demo.experiments.demo.keyboard.KeyboardDemo
import com.alexrdclement.uiplayground.app.demo.experiments.demo.layout.FlexGridDemo
import com.alexrdclement.uiplayground.app.demo.experiments.demo.scroll.AnimateScrollItemVisibleDemo
import com.alexrdclement.uiplayground.app.demo.experiments.demo.shape.PolygonMorphDemo
import com.alexrdclement.uiplayground.app.demo.experiments.demo.uievent.UiEventDemo
import com.alexrdclement.uiplayground.app.demo.experiments.demo.visibility.CapturedVisibilityDemo
import com.alexrdclement.uiplayground.app.demo.experiments.navigation.Experiment
import com.embarrasdf.palette.theme.components.layout.Scaffold

@Composable
fun ExperimentScreen(
    experiment: Experiment,
    onNavigateUp: () -> Unit,
    onConfigureClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            DemoTopBar(
                title = experiment.title,
                onNavigateUp = onNavigateUp,
                onConfigureClick = onConfigureClick,
            )
        },
    ) { innerPadding ->
        when (experiment) {
            Experiment.AnimateScrollItemVisible -> AnimateScrollItemVisibleDemo(
                modifier = Modifier.padding(innerPadding),
            )
            Experiment.Blur -> BlurDemo(
                modifier = Modifier.padding(innerPadding),
            )
            Experiment.CapturedAnimatedVisibility -> CapturedVisibilityDemo(
                modifier = Modifier.padding(innerPadding),
            )
            Experiment.FlexBoxAndGrid -> FlexGridDemo(
                modifier = Modifier.padding(innerPadding),
            )
            Experiment.Gradients -> GradientDemo(
                modifier = Modifier.padding(innerPadding),
            )
            Experiment.Keyboard -> KeyboardDemo(
                modifier = Modifier.padding(innerPadding),
            )
            Experiment.PolygonMorph -> PolygonMorphDemo(
                modifier = Modifier.padding(innerPadding),
            )
            Experiment.UiEvent -> UiEventDemo(
                modifier = Modifier.padding(innerPadding),
            )
        }
    }
}
