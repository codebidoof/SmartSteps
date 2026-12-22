package kr.co.mky.smartsteps.core.designsystem.component

import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import kr.co.mky.smartsteps.core.designsystem.theme.SmartStepsTheme
import kr.co.mky.smartsteps.core.designsystem.theme.Spacing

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
