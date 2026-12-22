package kr.co.mky.smartsteps.core.designsystem.component

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.DeviceConfigurationOverride
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.FontScale
import androidx.compose.ui.test.ForcedSize
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.TouchInjectionScope
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onChildren
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.test.then
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isGreaterThan
import assertk.assertions.isLessThanOrEqualTo
import assertk.assertions.isTrue
import kr.co.mky.smartsteps.core.designsystem.theme.SmartStepsTheme
import org.junit.Rule
import org.junit.Test

class WheelPickerTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    private val heights = Column("키", (100..250).map { "$it" }, "170", "cm")
    private val years = Column("연도", (2020..2028).map { "$it" }, "2026", "년", last = "2026")

    @Test
    fun opensAtSelectedValueWithoutReportingChange() {
        show(heights)

        wheel("키").assert(hasState("170cm"))
        assertThat(heights.reported).isEmpty()
    }

    @Test
    fun releaseBetweenValues_selectsNearest() {
        show(heights)

        wheel("키").performTouchInput { drag(rows = 1.3f) }
        composeTestRule.waitForIdle()
        assertThat(heights.selected).isEqualTo("171")

        wheel("키").performTouchInput { drag(rows = 1.7f) }
        composeTestRule.waitForIdle()
        assertThat(heights.selected).isEqualTo("173")
    }

    @Test
    fun tappingVisibleValue_selectsIt() {
        show(heights)

        wheel("키").performTouchInput { click(center.copy(y = centerY + 2 * RowHeight.toPx())) }
        composeTestRule.waitForIdle()

        assertThat(heights.selected).isEqualTo("172")
        // 가운데로 이동했으므로 한 칸 아래를 누르면 다음 값이 선택된다.
        wheel("키").performTouchInput { click(center.copy(y = centerY + RowHeight.toPx())) }
        composeTestRule.waitForIdle()
        assertThat(heights.selected).isEqualTo("173")
    }

    @Test
    fun valueIsReportedWhileStillMoving() {
        show(heights)

        wheel("키").performTouchInput { dragWithoutRelease(rows = 2f) }
        composeTestRule.waitForIdle()
        assertThat(heights.selected).isEqualTo("172")

        wheel("키").performTouchInput { up() }
        composeTestRule.waitForIdle()
        assertThat(heights.selected).isEqualTo("172")
    }

    @Test
    fun flingReportsEveryStepInOrderAndSettles() {
        show(heights)

        composeTestRule.mainClock.autoAdvance = false
        wheel("키").performTouchInput { swipeUp(startY = centerY, endY = centerY - 90.dp.toPx(), durationMillis = 60) }
        composeTestRule.mainClock.advanceTimeBy(100)
        val whileMoving = heights.selected.toInt()
        composeTestRule.mainClock.autoAdvance = true
        composeTestRule.waitForIdle()

        assertThat(whileMoving).isGreaterThan(170)
        assertThat(heights.selected.toInt()).isGreaterThan(whileMoving)
        assertThat(heights.reported.zipWithNext().all { (before, after) -> after > before }).isTrue()
    }

    @Test
    fun lastValue_staysWhenPushedFurther() {
        val column = Column("키", (246..250).map { "$it" }, "250", "cm")
        show(column)

        wheel("키").performTouchInput { swipeUp() }
        composeTestRule.waitForIdle()

        assertThat(column.selected).isEqualTo("250")
        assertThat(column.reported).isEmpty()
    }

    @Test
    fun columnsMoveIndependently() {
        val feet = Column("피트", (3..8).map { "$it" }, "5", "ft")
        val inches = Column("인치", (0..11).map { "$it" }, "7", "in")
        show(feet, inches)

        wheel("피트").performTouchInput { drag(rows = 1f) }
        composeTestRule.waitForIdle()

        assertThat(feet.selected).isEqualTo("6")
        assertThat(inches.selected).isEqualTo("7")
        wheel("피트").assert(hasState("6ft"))
        wheel("인치").assert(hasState("7in"))
    }

    @Test
    fun unselectableValue_returnsToNearestAndIsNeverReported() {
        show(years)

        wheel("연도").performTouchInput { drag(rows = 2f) }
        composeTestRule.waitForIdle()

        assertThat(years.selected).isEqualTo("2026")
        assertThat(years.reported).isEmpty()
        // 휠이 2026년으로 돌아와 있어야 한 칸 위가 2025년이다.
        wheel("연도").performTouchInput { drag(rows = -1f) }
        composeTestRule.waitForIdle()
        assertThat(years.selected).isEqualTo("2025")
    }

    @Test
    fun wheelStillReturns_afterReturningIsInterrupted() {
        show(years)

        composeTestRule.mainClock.autoAdvance = false
        wheel("연도").performTouchInput { drag(rows = 2f) }
        composeTestRule.mainClock.advanceTimeBy(64)
        wheel("연도").performTouchInput { drag(rows = 1f) }
        composeTestRule.mainClock.advanceTimeBy(64)
        composeTestRule.mainClock.autoAdvance = true
        composeTestRule.waitForIdle()

        wheel("연도").performTouchInput { drag(rows = -1f) }
        composeTestRule.waitForIdle()
        assertThat(years.selected).isEqualTo("2025")
    }

    @Test
    fun tappingUnselectableValue_doesNothing() {
        show(years)

        wheel("연도").performTouchInput { click(center.copy(y = centerY + RowHeight.toPx())) }
        composeTestRule.waitForIdle()

        assertThat(years.selected).isEqualTo("2026")
        assertThat(years.reported).isEmpty()
    }

    @Test
    fun screenReader_readsOneAdjustableElement() {
        show(heights)

        wheel("키")
            .assert(hasState("170cm"))
            .assert(
                SemanticsMatcher.expectValue(
                    SemanticsProperties.ProgressBarRangeInfo,
                    ProgressBarRangeInfo(current = 70f, range = 0f..150f, steps = 149),
                ),
            )
        wheel("키").onChildren().assertCountEquals(0)
    }

    @Test
    fun screenReaderAdjustment_movesOneStep() {
        show(heights)

        wheel("키").performSemanticsAction(SemanticsActions.SetProgress) { it(71f) }
        composeTestRule.waitForIdle()
        wheel("키").assert(hasState("171cm"))

        wheel("키").performSemanticsAction(SemanticsActions.SetProgress) { it(70f) }
        composeTestRule.waitForIdle()
        wheel("키").assert(hasState("170cm"))
        assertThat(heights.reported).containsExactly(171, 170)
    }

    @Test
    fun screenReaderAdjustment_stopsAtLastSelectableValue() {
        show(years)

        wheel("연도").performSemanticsAction(SemanticsActions.SetProgress) { assertThat(it(7f)).isEqualTo(false) }
        composeTestRule.waitForIdle()

        assertThat(years.reported).isEmpty()
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun arrowKeys_moveOneStep() {
        show(heights)

        wheel("키").requestFocus().performKeyInput { pressKey(Key.DirectionDown) }
        composeTestRule.waitForIdle()
        assertThat(heights.selected).isEqualTo("171")

        wheel("키").performKeyInput {
            pressKey(Key.DirectionUp)
            pressKey(Key.DirectionUp)
        }
        composeTestRule.waitForIdle()
        assertThat(heights.selected).isEqualTo("169")
        // 눈에 보이는 자리도 함께 옮겨졌는지 한 칸 아래를 눌러 확인한다.
        wheel("키").performTouchInput { click(center.copy(y = centerY + RowHeight.toPx())) }
        composeTestRule.waitForIdle()
        assertThat(heights.selected).isEqualTo("170")
    }

    @Test
    fun externalChange_movesWheel() {
        show(heights)

        composeTestRule.runOnUiThread { heights.selectedIndex = 20 }
        composeTestRule.waitForIdle()
        wheel("키").performTouchInput { drag(rows = 1f) }
        composeTestRule.waitForIdle()

        assertThat(heights.selected).isEqualTo("121")
    }

    @Test
    fun largeFontDateWheel_fitsInColumns() {
        val columns = listOf(years, Column("월", (1..12).map { "$it" }, "12", "월"), Column("일", (1..31).map { "$it" }, "22", "일"))
        val columnWidth = (360.dp - 96.dp) / 3
        val widths = mutableListOf<Float>()
        var available = 0f
        setSizedContent {
            val measurer = rememberTextMeasurer()
            val density = LocalDensity.current
            val unitStyle = MaterialTheme.typography.labelLarge
            val wheelColumns = columns.map { it.toWheelColumn() }
            val sizes = measureWheel(wheelColumns, columnWidth, SmartStepsTheme.numbers.metric, unitStyle, measurer, density)
            fun width(text: String, style: TextStyle) = measurer.measure(text, style, softWrap = false).size.width
            widths.clear()
            wheelColumns.mapTo(widths) {
                width(it.widestText(), sizes.numberStyle(0)) + width(it.unit!!, unitStyle) + with(density) { WheelUnitGap.toPx() }
            }
            available = with(density) { columnWidth.toPx() }
            Box(Modifier.padding(horizontal = 48.dp).fillMaxWidth()) { SmartStepsWheelPicker(wheelColumns) }
        }
        composeTestRule.waitForIdle()

        widths.forEach { assertThat(it).isLessThanOrEqualTo(available) }
    }

    private fun wheel(label: String): SemanticsNodeInteraction = composeTestRule.onNodeWithContentDescription(label)

    private fun hasState(text: String) = SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, text)

    private fun show(vararg columns: Column) {
        composeTestRule.setContent {
            SmartStepsTheme { SmartStepsWheelPicker(columns.map { it.toWheelColumn() }) }
        }
        composeTestRule.waitForIdle()
    }

    private fun setSizedContent(content: @Composable () -> Unit) {
        composeTestRule.setContent {
            DeviceConfigurationOverride(
                DeviceConfigurationOverride.ForcedSize(DpSize(360.dp, 640.dp)) then DeviceConfigurationOverride.FontScale(2f),
            ) {
                SmartStepsTheme(content = content)
            }
        }
    }

    /** 위로 [rows]칸만큼 끌고, 튕기지 않도록 멈췄다가 손을 뗀다. */
    private fun TouchInjectionScope.drag(rows: Float) {
        dragWithoutRelease(rows)
        up()
    }

    private fun TouchInjectionScope.dragWithoutRelease(rows: Float) {
        val direction = if (rows > 0) -1 else 1
        down(center)
        moveBy(center.copy(x = 0f, y = direction * viewConfiguration.touchSlop))
        val distance = -rows * RowHeight.toPx()
        repeat(10) { moveBy(center.copy(x = 0f, y = distance / 10)) }
        repeat(5) { moveBy(center.copy(x = 0f, y = 0f), delayMillis = 100) }
    }

    /** 화면 상태를 흉내 낸다. 바뀐 위치를 저장하고 다시 내려보낸다. */
    private class Column(
        val label: String,
        val values: List<String>,
        initial: String,
        val unit: String,
        private val last: String = values.last(),
    ) {
        var selectedIndex by mutableIntStateOf(values.indexOf(initial))
        val reported = mutableListOf<Int>()
        val selected: String get() = values[selectedIndex]

        fun toWheelColumn() = SmartStepsWheelColumn(
            label = label,
            values = values,
            selectedIndex = selectedIndex,
            onSelectedIndexChange = {
                selectedIndex = it
                reported += values[it].toInt()
            },
            unit = unit,
            selectableIndices = 0..values.indexOf(last),
        )
    }

    private companion object {
        val RowHeight = 48.dp
    }
}
