package kr.co.mky.smartsteps.core.designsystem.component

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogWindowProvider
import kr.co.mky.smartsteps.core.designsystem.theme.Spacing

/*
 * 다이얼로그와 바텀시트가 함께 쓰는 조각
 */

private const val SCRIM_ALPHA = 0.4f
private val IconBoxSize = 64.dp
private val IconSize = 34.dp

internal val scrimColor: Color
    @Composable get() = MaterialTheme.colorScheme.scrim.copy(alpha = SCRIM_ALPHA)

/** 디자인의 스크림과 시트 면이 화면 끝까지 그대로 보이도록, 시스템이 창에 덧씌우는 색을 끈다. */
@Composable
internal fun SetUpModalWindow() {
    val window = (LocalView.current.parent as? DialogWindowProvider)?.window ?: return
    SideEffect {
        window.setDimAmount(0f)
        // 3버튼 내비게이션 바 뒤에 까는 반투명한 띠
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) window.isNavigationBarContrastEnforced = false
    }
}

/**
 * 아이콘, 제목, 설명, 내용을 담고 길어지면 스크롤되는 영역.
 *
 * 여백을 스크롤 안에 두어, 가장자리에 놓인 필드의 포커스 테두리가 잘리지 않게 한다.
 */
@Composable
internal fun ModalBody(
    title: String,
    description: String?,
    icon: Painter?,
    titleGap: Dp,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    centered: Boolean = false,
    content: @Composable (ColumnScope.() -> Unit)? = null,
) {
    val alignment = if (centered) Alignment.CenterHorizontally else Alignment.Start
    val textAlign = if (centered) TextAlign.Center else TextAlign.Start

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(contentPadding),
        verticalArrangement = Arrangement.spacedBy(Spacing.space4),
        horizontalAlignment = alignment,
    ) {
        if (icon != null) {
            Box(
                modifier = Modifier
                    .size(IconBoxSize)
                    .background(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.shapes.medium),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = icon,
                    contentDescription = null,
                    modifier = Modifier.size(IconSize),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(titleGap), horizontalAlignment = alignment) {
            Text(
                text = title,
                modifier = Modifier.semantics { heading() },
                style = MaterialTheme.typography.headlineSmall,
                textAlign = textAlign,
            )
            if (description != null) {
                Text(
                    text = description,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = textAlign,
                )
            }
        }
        content?.invoke(this)
    }
}

/** 버튼이 스스로 너비를 정하지 않아도 모두 같은 너비로 채워 세로로 쌓는다. */
@Composable
internal fun StackedButtons(modifier: Modifier = Modifier, buttons: @Composable () -> Unit) {
    Layout(content = buttons, modifier = modifier) { measurables, constraints ->
        val gap = Spacing.space1.roundToPx()
        val placeables = measurables.map {
            it.measure(constraints.copy(minWidth = constraints.maxWidth, minHeight = 0))
        }
        val height = placeables.sumOf { it.height } + gap * (placeables.size - 1).coerceAtLeast(0)
        layout(constraints.maxWidth, height) {
            var y = 0
            placeables.forEach {
                it.placeRelative(0, y)
                y += it.height + gap
            }
        }
    }
}

/** 창의 빈 곳을 누르면 [onTap]을 부른다. 위에 놓인 면은 [consumeTaps]로 막는다. */
@Composable
internal fun Modifier.onEmptyAreaTap(onTap: () -> Unit): Modifier {
    val currentOnTap by rememberUpdatedState(onTap)
    return pointerInput(Unit) { detectTapGestures { currentOnTap() } }
}

/** 이 요소를 누른 것이 뒤의 빈 곳을 누른 것으로 처리되지 않게 한다. */
internal fun Modifier.consumeTaps(): Modifier = pointerInput(Unit) { detectTapGestures {} }
