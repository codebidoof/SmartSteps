package kr.co.mky.smartsteps.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Constraints
import kr.co.mky.smartsteps.core.designsystem.R
import kr.co.mky.smartsteps.core.designsystem.theme.ControlSize
import kr.co.mky.smartsteps.core.designsystem.theme.SmartStepsTheme
import kr.co.mky.smartsteps.core.designsystem.theme.Spacing

enum class SmartStepsCalloutStyle { Warning, Info }

/** 콜아웃이 알리는 상태를 해결하는 버튼 */
@Immutable
class SmartStepsCalloutAction(val text: String, val onClick: () -> Unit)

/** 글자 옆에 버튼을 두고도 한 줄에 들어가야 하는 글자 수. 모자라면 버튼을 글자 아래로 내린다. */
private const val MIN_CHARS_BESIDE_ACTION = 10

/** 일시정지나 오프라인처럼 계속되는 상태를 알린다. 상태가 끝날 때까지 화면에 남겨 둔다. */
@Composable
fun SmartStepsCallout(
    title: String,
    message: String,
    style: SmartStepsCalloutStyle,
    icon: Painter,
    modifier: Modifier = Modifier,
    action: SmartStepsCalloutAction? = null,
) {
    val colors = SmartStepsTheme.colors
    val container = when (style) {
        SmartStepsCalloutStyle.Warning -> colors.warningContainer
        SmartStepsCalloutStyle.Info -> colors.infoContainer
    }
    val content = when (style) {
        SmartStepsCalloutStyle.Warning -> colors.onWarningContainer
        SmartStepsCalloutStyle.Info -> colors.onInfoContainer
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.small,
        color = container,
        contentColor = content,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = Spacing.space4, vertical = Spacing.space3),
            horizontalArrangement = Arrangement.spacedBy(Spacing.space3),
        ) {
            Icon(painter = icon, contentDescription = null)
            TextWithAction(
                text = {
                    Column(
                        Modifier.semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
                    ) {
                        Text(text = title, style = MaterialTheme.typography.labelLarge)
                        Text(text = message, style = MaterialTheme.typography.bodyMedium)
                    }
                },
                action = {
                    if (action != null) {
                        BaseButton(
                            text = action.text,
                            onClick = action.onClick,
                            style = SmartStepsButtonStyle.Text,
                            minHeight = ControlSize.touch,
                            contentColor = content,
                        )
                    }
                },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun TextWithAction(
    text: @Composable () -> Unit,
    action: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    val charWidth = MaterialTheme.typography.bodyMedium.fontSize
    Layout(contents = listOf(text, action), modifier = modifier) { (textMeasurables, actionMeasurables), constraints ->
        val width = constraints.maxWidth
        val button = actionMeasurables.firstOrNull()?.measure(Constraints(maxWidth = width))
        val besideWidth = if (button == null) width else width - button.width - Spacing.space3.roundToPx()
        val isBeside = button == null || besideWidth >= MIN_CHARS_BESIDE_ACTION * charWidth.toPx()
        val body = textMeasurables.first().measure(Constraints.fixedWidth(if (isBeside) besideWidth else width))

        val height = when {
            button == null -> body.height
            isBeside -> maxOf(body.height, button.height)
            else -> body.height + button.height
        }
        layout(width, height) {
            body.placeRelative(0, 0)
            button?.placeRelative(x = width - button.width, y = if (isBeside) 0 else body.height)
        }
    }
}

@ComponentPreviews
@Composable
private fun CalloutPreview() {
    PreviewColumn {
        SmartStepsCallout(
            title = "측정이 일시정지됐어요",
            message = "지금 걷는 걸음은 기록되지 않아요.",
            style = SmartStepsCalloutStyle.Warning,
            icon = painterResource(R.drawable.ic_error),
        )
        SmartStepsCallout(
            title = "인터넷에 연결되어 있지 않아요",
            message = "연결되면 다시 질문할 수 있어요. 지난 대화는 볼 수 있어요.",
            style = SmartStepsCalloutStyle.Warning,
            icon = painterResource(R.drawable.ic_wifi_off),
        )
        SmartStepsCallout(
            title = "이 기기에는 걸음 센서가 없어요",
            message = "걸음 수를 직접 입력할 수 있어요.",
            style = SmartStepsCalloutStyle.Info,
            icon = painterResource(R.drawable.ic_error),
        )
    }
}

@ComponentPreviews
@Composable
private fun CalloutWithActionPreview() {
    PreviewColumn {
        SmartStepsCallout(
            title = "신체 활동 권한이 꺼져 있어요",
            message = "다시 켜야 걸음을 셀 수 있어요.",
            style = SmartStepsCalloutStyle.Warning,
            icon = painterResource(R.drawable.ic_error),
            action = SmartStepsCalloutAction("설정 열기", onClick = {}),
        )
        SmartStepsCallout(
            title = "이 기기에는 걸음 센서가 없어요",
            message = "걸음 수를 직접 입력할 수 있어요.",
            style = SmartStepsCalloutStyle.Info,
            icon = painterResource(R.drawable.ic_error),
            action = SmartStepsCalloutAction("직접 입력", onClick = {}),
        )
    }
}
