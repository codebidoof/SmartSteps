package kr.co.mky.smartsteps.core.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kr.co.mky.smartsteps.core.designsystem.theme.SmartStepsTheme
import kr.co.mky.smartsteps.core.designsystem.theme.Spacing

private val MaxWidth = 560.dp
private val MinHeight = 48.dp

/**
 * 스낵바 자리. 화면에서는 `Scaffold`의 `snackbarHost`에 둔다.
 *
 * 다이얼로그와 시트는 화면과 다른 창이므로 이 자리의 스낵바를 가린다. 열린 창에서 띄울 메시지는 그 창의 `snackbarHostState`로 보낸다.
 * 같은 [hostState]를 두 곳에 넘기면 메시지가 두 번 보이므로 창마다 따로 만든다.
 */
@Composable
fun SmartStepsSnackbarHost(hostState: SnackbarHostState, modifier: Modifier = Modifier) {
    SnackbarHost(hostState = hostState, modifier = modifier) { data ->
        SmartStepsSnackbar(data.visuals.message, Modifier.padding(Spacing.space4))
    }
}

@Composable
internal fun SmartStepsSnackbar(message: String, modifier: Modifier = Modifier) {
    val shape = MaterialTheme.shapes.extraSmall
    Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Surface(
            modifier = Modifier
                .widthIn(max = MaxWidth)
                .fillMaxWidth()
                .dropShadow(shape, SmartStepsTheme.shadows.level3)
                .consumeTaps(),
            shape = shape,
            color = MaterialTheme.colorScheme.inverseSurface,
            contentColor = MaterialTheme.colorScheme.inverseOnSurface,
        ) {
            Box(
                modifier = Modifier
                    .heightIn(min = MinHeight)
                    .padding(horizontal = Spacing.space4, vertical = Spacing.space2),
                contentAlignment = Alignment.CenterStart,
            ) {
                Text(text = message, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@ComponentPreviews
@Composable
private fun SnackbarPreview() {
    PreviewColumn {
        SmartStepsSnackbar("개인 설정을 저장했어요.")
        SmartStepsSnackbar("저장 공간이 부족해요. 공간을 비운 뒤 다시 시도해 주세요.")
    }
}

@Preview(name = "넓은 화면", widthDp = 820)
@Composable
private fun SnackbarWidePreview() {
    PreviewColumn {
        SmartStepsSnackbar("개인 설정을 저장했어요.")
    }
}
