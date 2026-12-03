package com.alexrdclement.uiplayground.app.demo.experiments.demo.layout

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlexAlignContent
import androidx.compose.foundation.layout.FlexAlignItems
import androidx.compose.foundation.layout.FlexBox
import androidx.compose.foundation.layout.FlexBoxConfig
import androidx.compose.foundation.layout.FlexDirection
import androidx.compose.foundation.layout.FlexJustifyContent
import androidx.compose.foundation.layout.FlexWrap
import androidx.compose.foundation.layout.Grid
import androidx.compose.foundation.layout.GridFlow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.alexrdclement.uiplayground.app.preview.UiPlaygroundPreview
import com.embarrasdf.palette.components.core.Text
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.demo.control.enumControl
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.components.demo.Demo
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf

enum class LayoutKind { FlexBox, Grid }

enum class FlexDirectionOption(val value: FlexDirection) {
    Row(FlexDirection.Row),
    RowReverse(FlexDirection.RowReverse),
    Column(FlexDirection.Column),
    ColumnReverse(FlexDirection.ColumnReverse),
}

enum class FlexWrapOption(val value: FlexWrap) {
    NoWrap(FlexWrap.NoWrap),
    Wrap(FlexWrap.Wrap),
    WrapReverse(FlexWrap.WrapReverse),
}

enum class FlexJustifyOption(val value: FlexJustifyContent) {
    Start(FlexJustifyContent.Start),
    End(FlexJustifyContent.End),
    Center(FlexJustifyContent.Center),
    SpaceBetween(FlexJustifyContent.SpaceBetween),
    SpaceAround(FlexJustifyContent.SpaceAround),
    SpaceEvenly(FlexJustifyContent.SpaceEvenly),
}

enum class FlexAlignItemsOption(val value: FlexAlignItems) {
    Start(FlexAlignItems.Start),
    End(FlexAlignItems.End),
    Center(FlexAlignItems.Center),
    Stretch(FlexAlignItems.Stretch),
}

enum class FlexAlignContentOption(val value: FlexAlignContent) {
    Start(FlexAlignContent.Start),
    End(FlexAlignContent.End),
    Center(FlexAlignContent.Center),
    Stretch(FlexAlignContent.Stretch),
    SpaceBetween(FlexAlignContent.SpaceBetween),
    SpaceAround(FlexAlignContent.SpaceAround),
}

enum class GridFlowOption(val value: GridFlow) {
    Row(GridFlow.Row),
    Column(GridFlow.Column),
}

@Stable
class FlexGridDemoState {
    var kind by mutableStateOf(LayoutKind.FlexBox)
    var itemCount by mutableIntStateOf(12)
    var gap by mutableFloatStateOf(8f)

    // FlexBox
    var direction by mutableStateOf(FlexDirectionOption.Row)
    var wrap by mutableStateOf(FlexWrapOption.Wrap)
    var justifyContent by mutableStateOf(FlexJustifyOption.Start)
    var alignItems by mutableStateOf(FlexAlignItemsOption.Start)
    var alignContent by mutableStateOf(FlexAlignContentOption.Start)

    /** 0 means unlimited. */
    var maxItemsInEachLine by mutableIntStateOf(0)
    var growFirst by mutableStateOf(false)

    // Grid
    var columns by mutableIntStateOf(4)
    var flow by mutableStateOf(GridFlowOption.Row)
    var heroSpan by mutableStateOf(true)
}

@Composable
fun rememberFlexGridDemoState() = remember { FlexGridDemoState() }

@Composable
fun FlexGridDemo(
    modifier: Modifier = Modifier,
    state: FlexGridDemoState = rememberFlexGridDemoState(),
) {
    Demo(
        controls = flexGridControls(state),
        modifier = modifier.fillMaxSize(),
    ) {
        val contentModifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
        when (state.kind) {
            LayoutKind.FlexBox -> FlexBoxContent(state = state, modifier = contentModifier)
            LayoutKind.Grid -> GridContent(state = state, modifier = contentModifier)
        }
    }
}

@Composable
private fun FlexBoxContent(
    state: FlexGridDemoState,
    modifier: Modifier = Modifier,
) {
    FlexBox(
        // Config is read during measure: changing it re-measures without recomposing children.
        config = FlexBoxConfig {
            direction(state.direction.value)
            wrap(state.wrap.value)
            justifyContent(state.justifyContent.value)
            alignItems(state.alignItems.value)
            alignContent(state.alignContent.value)
            if (state.maxItemsInEachLine > 0) maxItemsInEachLine(state.maxItemsInEachLine)
            gap(state.gap.dp)
        },
        modifier = modifier
            .fillMaxWidth()
            .border(width = 1.dp, color = PaletteTheme.semantic.color.outline),
    ) {
        repeat(state.itemCount) { index ->
            LayoutItem(
                index = index,
                modifier = Modifier
                    .size(width = (40 + (index % 4) * 16).dp, height = (40 + (index % 3) * 20).dp)
                    .then(
                        if (index == 0 && state.growFirst) Modifier.flex { grow(1f) } else Modifier,
                    ),
            )
        }
    }
}

@Composable
private fun GridContent(
    state: FlexGridDemoState,
    modifier: Modifier = Modifier,
) {
    Grid(
        config = {
            repeat(state.columns) { column(1.fr) }
            flow = state.flow.value
            gap(state.gap.dp)
        },
        modifier = modifier.fillMaxWidth(),
    ) {
        repeat(state.itemCount) { index ->
            val isHero = index == 0 && state.heroSpan
            LayoutItem(
                index = index,
                modifier = Modifier
                    .then(
                        if (isHero) {
                            Modifier.gridItem(rowSpan = 2, columnSpan = 2.coerceAtMost(state.columns))
                        } else {
                            Modifier.gridItem()
                        },
                    )
                    .fillMaxWidth()
                    .height(if (isHero) 136.dp else 64.dp),
            )
        }
    }
}

@Composable
private fun LayoutItem(
    index: Int,
    modifier: Modifier = Modifier,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .background(Color.hsl(hue = (index * 37f) % 360f, saturation = 0.6f, lightness = 0.5f)),
    ) {
        Text(
            text = index.toString(),
            style = PaletteTheme.component.core.text.labelLarge,
        )
    }
}

private fun flexGridControls(state: FlexGridDemoState): PersistentList<Control> {
    val common = persistentListOf(
        enumControl(
            name = "Layout",
            values = { LayoutKind.entries },
            selectedValue = { state.kind },
            onValueChange = { state.kind = it },
        ),
        Control.Slider(
            name = "Items",
            value = { state.itemCount.toFloat() },
            onValueChange = { state.itemCount = it.toInt() },
            valueRange = { 1f..40f },
            stepIncrement = 1f,
        ),
        Control.Slider(
            name = "Gap",
            value = { state.gap },
            onValueChange = { state.gap = it },
            valueRange = { 0f..32f },
        ),
    )
    return when (state.kind) {
        LayoutKind.FlexBox -> common.addAll(flexBoxControls(state))
        LayoutKind.Grid -> common.addAll(gridControls(state))
    }
}

private fun flexBoxControls(state: FlexGridDemoState): List<Control> = listOf(
    enumControl(
        name = "Direction",
        values = { FlexDirectionOption.entries },
        selectedValue = { state.direction },
        onValueChange = { state.direction = it },
    ),
    enumControl(
        name = "Wrap",
        values = { FlexWrapOption.entries },
        selectedValue = { state.wrap },
        onValueChange = { state.wrap = it },
    ),
    enumControl(
        name = "Justify content",
        values = { FlexJustifyOption.entries },
        selectedValue = { state.justifyContent },
        onValueChange = { state.justifyContent = it },
    ),
    enumControl(
        name = "Align items",
        values = { FlexAlignItemsOption.entries },
        selectedValue = { state.alignItems },
        onValueChange = { state.alignItems = it },
    ),
    enumControl(
        name = "Align content",
        values = { FlexAlignContentOption.entries },
        selectedValue = { state.alignContent },
        onValueChange = { state.alignContent = it },
    ),
    Control.Slider(
        name = {
            val max = state.maxItemsInEachLine
            "Max items per line: ${if (max == 0) "unlimited" else max}"
        },
        value = { state.maxItemsInEachLine.toFloat() },
        onValueChange = { state.maxItemsInEachLine = it.toInt() },
        valueRange = { 0f..8f },
        stepIncrement = 1f,
    ),
    Control.Toggle(
        name = "Grow first item",
        value = { state.growFirst },
        onValueChange = { state.growFirst = it },
    ),
)

private fun gridControls(state: FlexGridDemoState): List<Control> = listOf(
    Control.Slider(
        name = "Columns",
        value = { state.columns.toFloat() },
        onValueChange = { state.columns = it.toInt() },
        valueRange = { 1f..8f },
        stepIncrement = 1f,
    ),
    enumControl(
        name = "Flow",
        values = { GridFlowOption.entries },
        selectedValue = { state.flow },
        onValueChange = { state.flow = it },
    ),
    Control.Toggle(
        name = "Span first item 2×2",
        value = { state.heroSpan },
        onValueChange = { state.heroSpan = it },
    ),
)

@Preview
@Composable
private fun Preview() {
    UiPlaygroundPreview {
        FlexGridDemo()
    }
}
