package kr.co.mky.smartsteps.core.designsystem.component

import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import kr.co.mky.smartsteps.core.designsystem.theme.SmartStepsTheme
import kr.co.mky.smartsteps.core.designsystem.theme.Spacing
import java.util.Locale

/** 모든 공용 컴포넌트를 라이트, 다크, 글자 크기 200%로 보여 준다. */
@Preview(name = "라이트", widthDp = 360)
@Preview(name = "다크", widthDp = 360, uiMode = UI_MODE_NIGHT_YES)
@Preview(name = "200%", widthDp = 360, fontScale = 2f)
internal annotation class ComponentPreviews

@Composable
internal fun PreviewColumn(content: @Composable () -> Unit) {
    SmartStepsTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Spacing.space4),
                verticalArrangement = Arrangement.spacedBy(Spacing.space4),
            ) {
                content()
            }
        }
    }
}

@Composable
internal fun stepGoalWheelColumn() =
    previewWheelColumn("하루 목표 걸음 수", (1..40).map { String.format(Locale.KOREA, "%,d", it * 1_000) }, "6,000")

/** 2026년 12월 22일까지만 고를 수 있는 날짜 */
@Composable
internal fun dateWheelColumns() = listOf(
    previewWheelColumn("연도", (2020..2028).map { "$it" }, "2026", "년", last = "2026"),
    previewWheelColumn("월", (1..12).map { "$it" }, "12", "월"),
    previewWheelColumn("일", (1..31).map { "$it" }, "22", "일", last = "22"),
)

@Composable
internal fun previewWheelColumn(
    label: String,
    values: List<String>,
    selected: String,
    unit: String? = null,
    last: String = values.last(),
): SmartStepsWheelColumn {
    var selectedIndex by remember { mutableIntStateOf(values.indexOf(selected)) }
    return SmartStepsWheelColumn(
        label = label,
        values = values,
        selectedIndex = selectedIndex,
        onSelectedIndexChange = { selectedIndex = it },
        unit = unit,
        selectableIndices = 0..values.indexOf(last),
    )
}
