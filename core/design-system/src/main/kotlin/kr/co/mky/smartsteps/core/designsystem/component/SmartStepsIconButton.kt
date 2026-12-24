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

/** 비활성 아이콘에 쓰는 `onSurface`의 투명도. 글자에 쓰는 [DISABLED_CONTENT_ALPHA]와 값이 다르다. */
private const val DISABLED_ICON_ALPHA = 0.3f

/**
 * 활성 상태인 아이콘 버튼의 색. 지정하지 않으면 `onSurfaceVariant`를 쓴다.
 *
 * [SmartStepsTopBar]가 브랜드 색 면(`field`) 위에 놓일 때 안쪽 버튼의 색을 `onField`로 바꾸는 데 쓴다.
 */
internal val LocalIconButtonColor = compositionLocalOf { Color.Unspecified }

/**
 * 글자 없이 아이콘만 보여 주는 원형 버튼이다.
 *
 * 아이콘 바깥쪽을 눌러도 반응하도록 누르는 영역을 48dp로 두고, 키보드로 포커스를 받으면 둘레에 테두리를 그린다.
 *
 * @param icon 표시할 아이콘. 크기를 따로 맞추지 않으므로 24dp로 만든 것을 넘긴다.
 * @param contentDescription 스크린 리더가 읽을 설명. 아이콘만으로는 뜻을 알 수 없으므로 누르면 하는 일을 반드시 적는다.
 * @param onClick 버튼을 누르면 호출된다. 비활성일 때는 호출되지 않는다.
 * @param modifier 버튼 바깥쪽에 적용할 Modifier
 * @param enabled `false`면 아이콘을 흐리게 표시하고, 스크린 리더가 사용할 수 없는 상태임을 알린다.
 */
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
            // 상위에서 정한 색이 없을 때만 기본색 사용
            contentColor = LocalIconButtonColor.current.takeOrElse { colors.onSurfaceVariant },
            // 비활성 색은 LocalIconButtonColor의 영향을 받지 않음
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
