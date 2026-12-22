package kr.co.mky.smartsteps.core.designsystem.component

import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.BoxWithConstraintsScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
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

/** 화면 전체를 쓰는 다이얼로그와 시트용. 폰과 넓은 화면(820dp)을 함께 보여 준다. */
@Preview(name = "라이트", widthDp = 390, heightDp = 720)
@Preview(name = "다크", widthDp = 390, heightDp = 720, uiMode = UI_MODE_NIGHT_YES)
@Preview(name = "200%", widthDp = 360, heightDp = 720, fontScale = 2f)
@Preview(name = "넓은 화면", widthDp = 820, heightDp = 720)
internal annotation class ModalPreviews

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

/** 창 안쪽의 배치만 보여 준다. 프리뷰는 새 창을 그리지 못한다. */
@Composable
internal fun PreviewScreen(
    modifier: Modifier = Modifier,
    content: @Composable BoxWithConstraintsScope.() -> Unit,
) {
    SmartStepsTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            BoxWithConstraints(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.BottomCenter,
                content = content,
            )
        }
    }
}

internal const val DISK_FULL_MESSAGE = "저장 공간이 부족해요. 공간을 비운 뒤 다시 시도해 주세요."

@Composable
internal fun snackbarHostStateShowing(message: String): SnackbarHostState {
    val state = remember { SnackbarHostState() }
    LaunchedEffect(state) { state.showSnackbar(message) }
    return state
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
