package com.example.smart_expense_tracker.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import kotlin.math.roundToInt

data class BarChartData(
    val label: String,
    val value: Float,
    val color: Color
)

@Composable
fun WeeklyBarChart(data: List<BarChartData>, modifier: Modifier = Modifier) {
    BarChart(
        data = data,
        modifier = modifier,
        barWidth = 32.dp,
        labelsToShow = 7
    )
}

@Composable
fun MonthlyBarChart(data: List<BarChartData>, modifier: Modifier = Modifier) {
    // 对于月份数据，确保始终显示月初、月中和月末的重要日期
    val labels = when {
        data.size <= 7 -> data.size // 如果少于等于7天，全部显示
        data.size <= 14 -> 7 // 如果8-14天，显示7个标签
        data.size <= 21 -> 10 // 如果15-21天，显示10个标签
        data.size <= 28 -> 14 // 如果22-28天，显示14个标签
        else -> 16 // 如果29-31天，显示16个标签，确保31号能被显示
    }
    BarChart(
        data = data,
        modifier = modifier,
        barWidth = 12.dp,
        labelsToShow = labels
    )
}

@Composable
fun YearlyBarChart(data: List<BarChartData>, modifier: Modifier = Modifier) {
    BarChart(
        data = data,
        modifier = modifier,
        barWidth = 20.dp,
        labelsToShow = 12
    )
}

@Composable
private fun BarChart(
    data: List<BarChartData>,
    modifier: Modifier = Modifier,
    barWidth: Dp = 32.dp,
    barSpacing: Dp = 16.dp,
    chartHeight: Dp = 200.dp,
    labelsToShow: Int = data.size
) {
    val maxValue = (data.maxOfOrNull { it.value } ?: 0f).let { if (it == 0f) 100f else it } * 1.2f

    val animationProgress = remember { Animatable(0f) }
    LaunchedEffect(data) {
        animationProgress.animateTo(1f, tween(durationMillis = 1000))
    }

    val contentWidth = remember(data.size, barWidth, barSpacing) {
        (data.size * (barWidth.value + barSpacing.value) + barSpacing.value).dp
    }
    val textMeasurer = rememberTextMeasurer()
    val colorScheme = MaterialTheme.colorScheme

    // 优化标签显示计算，确保月初、月中和月末的日期都能被显示
    val indicesToShow = remember(data.size, labelsToShow) {
        if (data.isEmpty() || labelsToShow <= 0) {
            emptySet()
        } else if (labelsToShow >= data.size) {
            data.indices.toSet()
        } else {
            val indices = mutableSetOf<Int>()
            indices.add(0) // 确保显示第一天
            
            if (labelsToShow > 1) {
                // 均匀分布中间标签
                val step = (data.size - 1).toFloat() / (labelsToShow - 1)
                repeat(labelsToShow - 2) { i ->
                    val index = (i * step).roundToInt()
                    if (index > 0 && index < data.size - 1) {
                        indices.add(index)
                    }
                }
                indices.add(data.size - 1) // 确保显示最后一天
            }
            
            indices
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(chartHeight + 40.dp)
            .horizontalScroll(rememberScrollState())
    ) {
        Canvas(
            modifier = Modifier
                .width(contentWidth)
                .fillMaxHeight()
                .padding(horizontal = 8.dp)
        ) {
            val yAxisLabelWidth = 40.dp.toPx()
            val xAxisLabelHeight = 30.dp.toPx()
            val canvasChartHeight = size.height - xAxisLabelHeight

            if (data.isEmpty()) return@Canvas

            // Draw Y-axis grid lines and labels
            val gridLineCount = 4
            (0..gridLineCount).forEach { i ->
                val y = canvasChartHeight - (canvasChartHeight / gridLineCount * i)
                drawLine(
                    color = colorScheme.outline.copy(alpha = 0.2f),
                    start = Offset(yAxisLabelWidth, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.dp.toPx()
                )
                val value = maxValue / gridLineCount * i
                val textResult = textMeasurer.measure(
                    String.format(Locale.getDefault(), "%.0f", value),
                    style = TextStyle(color = colorScheme.onSurface.copy(alpha = 0.6f), fontSize = 10.sp)
                )
                drawText(
                    textResult,
                    topLeft = Offset(yAxisLabelWidth - textResult.size.width - 4.dp.toPx(), y - textResult.size.height / 2)
                )
            }

            // Draw bars and labels
            data.forEachIndexed { index, barData ->
                val barSlotWidth = barWidth.toPx() + barSpacing.toPx()
                val barStartX = yAxisLabelWidth + barSlotWidth * index + barSpacing.toPx() / 2f

                val barHeight = (barData.value / maxValue) * canvasChartHeight * animationProgress.value
                val barTopY = canvasChartHeight - barHeight

                drawRoundRect(
                    color = barData.color,
                    topLeft = Offset(barStartX, barTopY),
                    size = Size(barWidth.toPx(), barHeight),
                    cornerRadius = CornerRadius(4.dp.toPx())
                )

                // Always draw value text, formatted to two decimal places
                val valueText = String.format(Locale.getDefault(), "%.2f", barData.value)
                val valueTextResult = textMeasurer.measure(
                    text = valueText,
                    style = TextStyle(color = colorScheme.onSurface, fontSize = 10.sp)
                )
                if (barData.value > 0) {
                    drawText(
                        valueTextResult,
                        topLeft = Offset(barStartX + barWidth.toPx() / 2 - valueTextResult.size.width / 2, barTopY - valueTextResult.size.height - 4.dp.toPx())
                    )
                }

                // Draw x-axis labels only for calculated indices
                if (index in indicesToShow) {
                    val labelTextResult = textMeasurer.measure(
                        text = barData.label,
                        style = TextStyle(color = colorScheme.onSurface.copy(alpha = 0.6f), fontSize = 10.sp)
                    )
                    drawText(
                        labelTextResult,
                        topLeft = Offset(barStartX + barWidth.toPx() / 2 - labelTextResult.size.width / 2, canvasChartHeight + 8.dp.toPx())
                    )
                }
            }
        }
    }
}
