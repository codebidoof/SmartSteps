package kr.co.mky.smartsteps.core.designsystem.component

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.times

private val MinRowHeight = 48.dp
private val MaxWheelHeight = 300.dp

/** 열의 양 끝 여백. 옆 열의 숫자와 붙지 않게 한다. */
private val ColumnPadding = 4.dp

private val CenterSize = 38.sp
private val NearSize = 32.sp
private val FarSize = 22.sp

/** 휠의 모든 열이 함께 쓰는 크기 */
@Immutable
internal class WheelSizes(
    val rowHeight: Dp,
    val visibleRows: Int,
    private val center: TextStyle,
    private val near: TextStyle,
    private val far: TextStyle,
) {
    fun numberStyle(distance: Int): TextStyle = when (distance) {
        0 -> center
        1 -> near
        else -> far
    }
}

/** 숫자의 폭이 모두 같으므로 글자 수가 가장 많은 값이 가장 넓다. */
internal fun SmartStepsWheelColumn.widestText(): String = values.maxBy { it.length }

/** 가장 넓은 값이 열에 들어가도록 숫자를 줄이고, 그 글자에 맞춰 줄 높이를 정한다. 열마다 크기가 달라지지 않게 같은 비율을 쓴다. */
internal fun measureWheel(
    columns: List<SmartStepsWheelColumn>,
    columnWidth: Dp,
    numberStyle: TextStyle,
    unitStyle: TextStyle,
    textMeasurer: TextMeasurer,
    density: Density,
): WheelSizes = with(density) {
    val center = numberStyle.copy(fontSize = CenterSize)
    val scale = columns.minOf { column ->
        val numberWidth = textMeasurer.measure(column.widestText(), center, softWrap = false).size.width
        val unitWidth = column.unit?.let {
            textMeasurer.measure(it, unitStyle, softWrap = false).size.width + WheelUnitGap.toPx()
        } ?: 0f
        fittingScale(numberWidth.toFloat(), columnWidth.toPx() - 2 * ColumnPadding.toPx() - unitWidth)
    }
    val lineHeightRatio = numberStyle.lineHeight.value / numberStyle.fontSize.value
    // Android 14부터 큰 글자는 덜 확대되므로 sp 값을 줄이면 비율이 어긋난다. 화면에 그려질 크기를 줄인다.
    fun styleOf(size: TextUnit): TextStyle {
        val drawnSize = size.toPx() * scale
        return numberStyle.copy(fontSize = drawnSize.toSp(), lineHeight = (drawnSize * lineHeightRatio).toSp())
    }

    val centerStyle = styleOf(CenterSize)
    val rowHeight = max(MinRowHeight, max(centerStyle.lineHeight.toDp(), unitStyle.lineHeight.toDp()))
    WheelSizes(
        rowHeight = rowHeight,
        visibleRows = visibleRows(rowHeight),
        center = centerStyle,
        near = styleOf(NearSize),
        far = styleOf(FarSize),
    )
}

/** 글자가 [available]을 넘을 때만 줄인다. */
internal fun fittingScale(width: Float, available: Float): Float =
    if (width <= available) 1f else (available / width).coerceAtLeast(MIN_SCALE)

/** 다섯 줄이 너무 높으면 세 줄만 보여 준다. */
internal fun visibleRows(rowHeight: Dp): Int = if (5 * rowHeight > MaxWheelHeight) 3 else 5

private const val MIN_SCALE = 0.2f
