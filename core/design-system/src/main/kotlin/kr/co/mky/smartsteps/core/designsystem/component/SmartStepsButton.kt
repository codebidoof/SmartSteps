package kr.co.mky.smartsteps.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kr.co.mky.smartsteps.core.designsystem.theme.ControlSize
import kr.co.mky.smartsteps.core.designsystem.theme.Spacing

enum class SmartStepsButtonStyle {
    /** 화면의 주요 동작. 한 화면에 하나만 둔다. */
    Primary,

    Outlined,

    /** 취소처럼 주요 동작 옆에 두는 보조 동작 */
    Text,

    /** 되돌릴 수 없는 동작. 확인 창에서만 쓴다. */
    Danger,
}

@Composable
fun SmartStepsButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: SmartStepsButtonStyle = SmartStepsButtonStyle.Primary,
    enabled: Boolean = true,
) {
    BaseButton(text, onClick, modifier, style, enabled)
}

/** @param contentColor 배경색이 있는 면 위의 텍스트 버튼처럼, 글자색을 면에 맞출 때 지정한다. */
@Composable
internal fun BaseButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: SmartStepsButtonStyle = SmartStepsButtonStyle.Primary,
    enabled: Boolean = true,
    minHeight: Dp = ControlSize.control,
    contentColor: Color = Color.Unspecified,
) {
    val colors = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.small
    val isText = style == SmartStepsButtonStyle.Text
    val container = when (style) {
        SmartStepsButtonStyle.Primary -> colors.primary
        SmartStepsButtonStyle.Danger -> colors.error
        SmartStepsButtonStyle.Outlined, SmartStepsButtonStyle.Text -> Color.Transparent
    }
    val content = when (style) {
        SmartStepsButtonStyle.Primary -> colors.onPrimary
        SmartStepsButtonStyle.Danger -> colors.onError
        SmartStepsButtonStyle.Outlined, SmartStepsButtonStyle.Text -> colors.primary
    }

    Button(
        onClick = onClick,
        modifier = modifier
            .focusRing(shape)
            .sizeIn(minWidth = ControlSize.touch, minHeight = minHeight),
        enabled = enabled,
        shape = shape,
        colors = ButtonDefaults.buttonColors(
            containerColor = container,
            contentColor = contentColor.takeOrElse { content },
            disabledContainerColor = if (isText) Color.Transparent else colors.onSurface.copy(alpha = DISABLED_CONTAINER_ALPHA),
            disabledContentColor = colors.onSurface.copy(alpha = DISABLED_CONTENT_ALPHA),
        ),
        elevation = null,
        border = if (style == SmartStepsButtonStyle.Outlined && enabled) BorderStroke(1.dp, colors.outline) else null,
        contentPadding = PaddingValues(
            horizontal = if (isText) Spacing.space3 else Spacing.space5,
            vertical = Spacing.space2,
        ),
    ) {
        Text(text = text, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
    }
}

@ComponentPreviews
@Composable
private fun ButtonPreview() {
    PreviewColumn {
        SmartStepsButton("시작", onClick = {}, modifier = Modifier.fillMaxWidth())
        SmartStepsButton("저장", onClick = {})
        SmartStepsButton("이번 주로 가기", onClick = {}, style = SmartStepsButtonStyle.Outlined)
        SmartStepsButton("취소", onClick = {}, style = SmartStepsButtonStyle.Text)
        SmartStepsButton("초기화", onClick = {}, style = SmartStepsButtonStyle.Danger)
    }
}

@ComponentPreviews
@Composable
private fun ButtonDisabledPreview() {
    PreviewColumn {
        SmartStepsButton("저장", onClick = {}, enabled = false)
        SmartStepsButton("이번 주로 가기", onClick = {}, style = SmartStepsButtonStyle.Outlined, enabled = false)
        SmartStepsButton("취소", onClick = {}, style = SmartStepsButtonStyle.Text, enabled = false)
        SmartStepsButton("초기화", onClick = {}, style = SmartStepsButtonStyle.Danger, enabled = false)
    }
}

/** 포커스는 대화형 모드에서 Tab 키로 옮겨야 보인다. */
@ComponentPreviews
@Composable
private fun ButtonFocusedPreview() {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }
    PreviewColumn {
        SmartStepsButton("저장", onClick = {}, modifier = Modifier.focusRequester(focusRequester))
    }
}
