package kr.co.mky.smartsteps.core.designsystem.component

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.res.painterResource
import kr.co.mky.smartsteps.core.designsystem.R
import kr.co.mky.smartsteps.core.designsystem.theme.ControlSize

private const val DISABLED_ICON_ALPHA = 0.3f

/** 아이콘 버튼의 색. 지정하지 않으면 `onSurfaceVariant`를 쓴다. */
internal val LocalIconButtonColor = compositionLocalOf { Color.Unspecified }

/** @param contentDescription 아이콘만으로는 뜻을 알 수 없으므로 누르면 하는 일을 반드시 적는다. */
@Composable
fun SmartStepsIconButton(
    icon: Painter,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = MaterialTheme.colorScheme
    IconButton(
        onClick = onClick,
        modifier = modifier
            .focusRing(CircleShape)
            .size(ControlSize.touch),
        enabled = enabled,
        colors = IconButtonDefaults.iconButtonColors(
            contentColor = LocalIconButtonColor.current.takeOrElse { colors.onSurfaceVariant },
            disabledContentColor = colors.onSurface.copy(alpha = DISABLED_ICON_ALPHA),
        ),
    ) {
        Icon(painter = icon, contentDescription = contentDescription)
    }
}

@ComponentPreviews
@Composable
private fun IconButtonPreview() {
    PreviewColumn {
        Row {
            SmartStepsIconButton(painterResource(R.drawable.ic_arrow_back), contentDescription = "뒤로 가기", onClick = {})
            SmartStepsIconButton(
                painterResource(R.drawable.ic_chevron_right),
                contentDescription = "다음 주",
                onClick = {},
                enabled = false,
            )
        }
    }
}
