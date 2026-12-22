package kr.co.mky.smartsteps.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kr.co.mky.smartsteps.core.designsystem.theme.SmartStepsTheme
import kr.co.mky.smartsteps.core.designsystem.theme.Spacing
import kotlin.math.abs

/**
 * 휠의 열 하나.
 *
 * @param label 스크린 리더가 읽는 이름. 한 휠 안에서 서로 달라야 한다.
 * @param values 위에서 아래로 보여 줄 값. 단위 환산과 숫자 형식은 화면이 정한다.
 * @param onSelectedIndexChange 휠이 움직이는 동안에도 가운데 값이 바뀔 때마다 불린다.
 * @param selectableIndices 고를 수 있는 위치. 벗어난 값은 흐리게 보이고 선택되지 않는다.
 */
@Immutable
class SmartStepsWheelColumn(
    val label: String,
    val values: List<String>,
    val selectedIndex: Int,
    val onSelectedIndexChange: (Int) -> Unit,
    val unit: String? = null,
    val selectableIndices: IntRange = values.indices,
) {
    init {
        require(!selectableIndices.isEmpty() && selectableIndices.first >= 0 && selectableIndices.last < values.size) {
            "고를 수 있는 위치 $selectableIndices 가 값 ${values.size}개를 벗어났다"
        }
        require(selectedIndex in selectableIndices) { "선택 위치 $selectedIndex 는 고를 수 없다" }
    }

    internal fun textAt(index: Int): String = values[index] + unit.orEmpty()
}

/** 가운데 강조된 자리의 값을 고르는 휠. 1개에서 3개의 열을 나란히 두며, 열은 따로 움직인다. */
@Composable
fun SmartStepsWheelPicker(columns: List<SmartStepsWheelColumn>, modifier: Modifier = Modifier) {
    require(columns.size in 1..3) { "열은 1개에서 3개까지 둘 수 있다" }
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val numberStyle = SmartStepsTheme.numbers.metric
    val unitStyle = MaterialTheme.typography.labelLarge

    BoxWithConstraints(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        val columnWidth = maxWidth / columns.size
        val sizes = remember(textMeasurer, density, numberStyle, unitStyle, columnWidth, columns.map { it.widestText() }) {
            measureWheel(columns, columnWidth, numberStyle, unitStyle, textMeasurer, density)
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(sizes.rowHeight + SelectionExtraHeight)
                .background(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.shapes.small),
        )
        Row {
            columns.forEach { column ->
                // 단위를 바꿔 열이 달라지면 스크롤 위치를 물려받지 않게 한다.
                key(column.label, column.unit) {
                    WheelColumn(column, sizes, Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun WheelColumn(column: SmartStepsWheelColumn, sizes: WheelSizes, modifier: Modifier = Modifier) {
    val state = remember { WheelColumnState(column) }
    state.column = column
    val scope = rememberCoroutineScope()

    LaunchedEffect(column.selectedIndex) { state.onSelectedIndexReceived(column.selectedIndex) }
    LaunchedEffect(state) { state.reportCenteredValues() }
    LaunchedEffect(state) { state.returnToSelectableValue() }

    Box(
        modifier = modifier
            .height(sizes.rowHeight * sizes.visibleRows)
            .focusRing(MaterialTheme.shapes.small)
            .onKeyEvent { event ->
                val step = when (event.key) {
                    Key.DirectionUp -> -1
                    Key.DirectionDown -> 1
                    else -> return@onKeyEvent false
                }
                if (event.type == KeyEventType.KeyDown) scope.launch { state.moveBy(step) }
                true
            }
            .focusable()
            // 열 전체를 조절 가능한 요소 하나로 읽는다. 앞뒤 값은 따로 읽지 않는다.
            .clearAndSetSemantics {
                val range = column.selectableIndices
                contentDescription = column.label
                stateDescription = column.textAt(column.selectedIndex)
                progressBarRangeInfo = ProgressBarRangeInfo(
                    current = column.selectedIndex.toFloat(),
                    range = range.first.toFloat()..range.last.toFloat(),
                    steps = (range.last - range.first - 1).coerceAtLeast(0),
                )
                setProgress { target ->
                    val step = stepsToward(target, column.selectedIndex)
                    val canMove = nearestSelectable(column.selectedIndex + step, range) != column.selectedIndex
                    if (canMove) scope.launch { state.moveBy(step) }
                    canMove
                }
            }
            // 끝에 닿은 뒤 남은 움직임으로 시트가 닫히거나 바깥 내용이 스크롤되지 않게 한다.
            .nestedScroll(ConsumeRemainingScroll),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            state = state.listState,
            contentPadding = PaddingValues(vertical = sizes.rowHeight * (sizes.visibleRows / 2)),
            flingBehavior = rememberSnapFlingBehavior(state.listState, SnapPosition.Start),
            overscrollEffect = null,
        ) {
            items(column.values.size) { index ->
                WheelValue(
                    text = column.values[index],
                    unit = column.unit,
                    distance = abs(index - state.centeredIndex),
                    selectable = index in column.selectableIndices,
                    sizes = sizes,
                    // 포커스와 스크린 리더는 열이 받으므로 누르기만 처리한다.
                    modifier = Modifier.pointerInput(index) {
                        detectTapGestures { scope.launch { state.onValueTapped(index) } }
                    },
                )
            }
        }
    }
}

@Composable
private fun WheelValue(
    text: String,
    unit: String?,
    distance: Int,
    selectable: Boolean,
    sizes: WheelSizes,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    val color = when {
        !selectable -> colors.onSurface.copy(alpha = DISABLED_CONTENT_ALPHA)
        distance == 0 -> colors.onPrimaryContainer
        else -> colors.onSurfaceVariant
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(sizes.rowHeight)
            .wrapContentHeight(),
        horizontalArrangement = Arrangement.spacedBy(WheelUnitGap, Alignment.CenterHorizontally),
    ) {
        Text(
            text = text,
            modifier = Modifier.alignByBaseline(),
            color = color,
            style = sizes.numberStyle(distance),
            softWrap = false,
            maxLines = 1,
        )
        if (unit != null) {
            Text(
                text = unit,
                modifier = Modifier.alignByBaseline(),
                color = color,
                style = if (distance == 0) typography.labelLarge else typography.bodyMedium,
                softWrap = false,
                maxLines = 1,
            )
        }
    }
}

/** 선택 표시는 줄보다 조금 높다. */
private val SelectionExtraHeight: Dp = 4.dp

internal val WheelUnitGap: Dp = Spacing.space1

@ComponentPreviews
@Composable
private fun WheelPickerOneColumnPreview() {
    PreviewColumn {
        SmartStepsWheelPicker(listOf(previewWheelColumn("키", (100..250).map { "$it" }, "170", "cm")))
        SmartStepsWheelPicker(listOf(stepGoalWheelColumn()))
    }
}

@ComponentPreviews
@Composable
private fun WheelPickerTwoColumnsPreview() {
    PreviewColumn {
        SmartStepsWheelPicker(
            listOf(
                previewWheelColumn("피트", (3..8).map { "$it" }, "5", "ft"),
                previewWheelColumn("인치", (0..11).map { "$it" }, "7", "in"),
            ),
        )
    }
}

@ComponentPreviews
@Composable
private fun WheelPickerThreeColumnsPreview() {
    PreviewColumn {
        SmartStepsWheelPicker(dateWheelColumns())
    }
}
