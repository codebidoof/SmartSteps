package kr.co.mky.smartsteps.core.designsystem.component

import androidx.compose.ui.unit.dp
import assertk.assertFailure
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import org.junit.jupiter.api.Test

class WheelTest {

    @Test
    fun `고를 수 있는 값에서는 그 자리에 머문다`() {
        assertThat(nearestSelectable(3, 2..6)).isEqualTo(3)
        assertThat(nearestSelectable(2, 2..6)).isEqualTo(2)
        assertThat(nearestSelectable(6, 2..6)).isEqualTo(6)
    }

    @Test
    fun `고를 수 없는 값에서는 가장 가까운 끝으로 돌아간다`() {
        assertThat(nearestSelectable(8, 0..6)).isEqualTo(6)
        assertThat(nearestSelectable(0, 2..6)).isEqualTo(2)
        assertThat(nearestSelectable(5, 3..3)).isEqualTo(3)
    }

    @Test
    fun `한 칸보다 작은 조절도 한 칸으로 본다`() {
        assertThat(stepsToward(target = 5.05f, current = 5)).isEqualTo(1)
        assertThat(stepsToward(target = 4.95f, current = 5)).isEqualTo(-1)
        assertThat(stepsToward(target = 6f, current = 5)).isEqualTo(1)
        assertThat(stepsToward(target = 5f, current = 5)).isEqualTo(0)
    }

    @Test
    fun `먼 목표는 그 값까지의 칸 수로 바꾼다`() {
        assertThat(stepsToward(target = 9f, current = 5)).isEqualTo(4)
        assertThat(stepsToward(target = 0f, current = 5)).isEqualTo(-5)
    }

    @Test
    fun `다섯 줄이 300dp를 넘을 때만 세 줄을 보여 준다`() {
        assertThat(visibleRows(48.dp)).isEqualTo(5)
        assertThat(visibleRows(60.dp)).isEqualTo(5)
        assertThat(visibleRows(60.5.dp)).isEqualTo(3)
        assertThat(visibleRows(81.dp)).isEqualTo(3)
    }

    @Test
    fun `열에 들어가는 숫자는 줄이지 않고 넘치는 숫자만 줄인다`() {
        assertThat(fittingScale(width = 80f, available = 80f)).isEqualTo(1f)
        assertThat(fittingScale(width = 100f, available = 50f)).isEqualTo(0.5f)
    }

    @Test
    fun `목록을 벗어난 범위와 고를 수 없는 선택값은 만들 수 없다`() {
        assertFailure { column(selected = 0, selectable = 0..3) }.isInstanceOf<IllegalArgumentException>()
        assertFailure { column(selected = 0, selectable = IntRange.EMPTY) }.isInstanceOf<IllegalArgumentException>()
        assertFailure { column(selected = 2, selectable = 0..1) }.isInstanceOf<IllegalArgumentException>()
    }

    private fun column(selected: Int, selectable: IntRange) = SmartStepsWheelColumn(
        label = "연도",
        values = listOf("2025", "2026", "2027"),
        selectedIndex = selected,
        onSelectedIndexChange = {},
        selectableIndices = selectable,
    )
}
