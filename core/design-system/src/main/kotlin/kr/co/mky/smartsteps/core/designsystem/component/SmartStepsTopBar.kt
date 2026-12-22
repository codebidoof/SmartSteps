package kr.co.mky.smartsteps.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kr.co.mky.smartsteps.core.designsystem.R
import kr.co.mky.smartsteps.core.designsystem.theme.SmartStepsTheme
import kr.co.mky.smartsteps.core.designsystem.theme.Spacing

private val BarHeight = 64.dp

/** 바의 양 끝에서 버튼까지의 거리는 8dp다. Material이 4dp를 이미 넣는다. */
private val EdgePadding = Spacing.space2 - 4.dp

/** 버튼과 제목 사이는 16dp다. Material이 4dp를 이미 넣는다. */
private val TitlePadding = Spacing.space4 - 4.dp

/**
 * 배경이 투명하므로 뒤 화면의 색이 상태 표시줄까지 이어진다. 상태 표시줄 높이만큼은 스스로 띄운다.
 *
 * @param title `null`이면 제목 없이 버튼만 보여 준다.
 * @param onBackClick 뒤로 갈 수 있는 화면에서 지정한다. 제목 앞에 뒤로 가기 버튼이 생긴다.
 * @param navigationIcon 메뉴처럼 뒤로 가기가 아닌 버튼을 제목 앞에 둘 때 지정한다.
 * @param onField 브랜드 색 면(`field`) 위에 놓을 때 `true`. 제목, 아이콘, 포커스 테두리를 `onField` 색으로 바꾼다.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmartStepsTopBar(
    title: String?,
    modifier: Modifier = Modifier,
    onBackClick: (() -> Unit)? = null,
    navigationIcon: @Composable (() -> Unit)? = onBackClick?.let { { BackButton(it) } },
    centered: Boolean = false,
    onField: Boolean = false,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val titleColor = if (onField) SmartStepsTheme.colors.onField else MaterialTheme.colorScheme.onSurface
    val colors = TopAppBarDefaults.topAppBarColors(
        containerColor = Color.Transparent,
        scrolledContainerColor = Color.Transparent,
        titleContentColor = titleColor,
    )
    val titleContent: @Composable () -> Unit = {
        if (title != null) {
            Text(
                text = title,
                modifier = Modifier
                    .padding(start = if (navigationIcon != null && !centered) TitlePadding else 0.dp)
                    .semantics { heading() },
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
    val navigationContent: @Composable () -> Unit = {
        if (navigationIcon != null) {
            Box(Modifier.padding(start = EdgePadding)) { navigationIcon() }
        }
    }
    val actionsContent: @Composable RowScope.() -> Unit = {
        Row(
            modifier = Modifier.padding(end = EdgePadding),
            verticalAlignment = Alignment.CenterVertically,
            content = actions,
        )
    }

    CompositionLocalProvider(
        LocalFocusRingColor provides if (onField) SmartStepsTheme.colors.onField else LocalFocusRingColor.current,
        LocalIconButtonColor provides if (onField) SmartStepsTheme.colors.onField else LocalIconButtonColor.current,
    ) {
        if (centered) {
            CenterAlignedTopAppBar(
                title = titleContent,
                modifier = modifier,
                navigationIcon = navigationContent,
                actions = actionsContent,
                expandedHeight = BarHeight,
                colors = colors,
            )
        } else {
            TopAppBar(
                title = titleContent,
                modifier = modifier,
                navigationIcon = navigationContent,
                actions = actionsContent,
                expandedHeight = BarHeight,
                colors = colors,
            )
        }
    }
}

@Composable
private fun BackButton(onClick: () -> Unit) {
    SmartStepsIconButton(
        icon = painterResource(R.drawable.ic_arrow_back),
        contentDescription = stringResource(R.string.navigate_back),
        onClick = onClick,
    )
}

@ComponentPreviews
@Composable
private fun TopBarPreview() {
    PreviewColumn {
        SmartStepsTopBar(title = "개인 설정", onBackClick = {})
        SmartStepsTopBar(title = "개인 설정")
        SmartStepsTopBar(
            title = null,
            actions = { SmartStepsButton("건너뛰기", onClick = {}, style = SmartStepsButtonStyle.Text) },
        )
    }
}

@ComponentPreviews
@Composable
private fun TopBarOnFieldPreview() {
    PreviewColumn {
        Box(Modifier.background(SmartStepsTheme.colors.field)) {
            SmartStepsTopBar(title = "Smart Step", onBackClick = {}, centered = true, onField = true)
        }
    }
}
