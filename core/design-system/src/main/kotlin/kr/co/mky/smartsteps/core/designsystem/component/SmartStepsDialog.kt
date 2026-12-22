package kr.co.mky.smartsteps.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kr.co.mky.smartsteps.core.designsystem.R
import kr.co.mky.smartsteps.core.designsystem.theme.SmartStepsTheme
import kr.co.mky.smartsteps.core.designsystem.theme.Spacing

private val MaxWidth = 400.dp

/**
 * 제목, 설명, [content]는 길어지면 스크롤되고 [buttons]는 항상 아래에 보인다. 뒤로 가기는 항상 [onDismissRequest]를 부른다.
 *
 * @param buttons 오른쪽에 맞춰 놓고, 한 줄에 들어가지 않으면 다음 줄로 내린다. [icon]이 있으면 너비를 채워 세로로 쌓는다.
 * @param icon 지정하면 제목 위 상자에 아이콘을 넣고 모든 내용을 가운데에 맞춘다.
 * @param dismissOnClickOutside 꼭 결정해야 하는 창에서는 `false`로 둔다.
 * @param snackbarHostState 창이 열린 채 띄울 메시지를 보내는 곳. 화면의 스낵바 자리와 다른 상태를 넘긴다.
 */
@Composable
fun SmartStepsDialog(
    title: String,
    onDismissRequest: () -> Unit,
    buttons: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
    icon: Painter? = null,
    dismissOnClickOutside: Boolean = true,
    snackbarHostState: SnackbarHostState? = null,
    content: @Composable (ColumnScope.() -> Unit)? = null,
) {
    Dialog(
        onDismissRequest = onDismissRequest,
        // 창이 화면 전체를 차지해 시스템이 바깥을 구분하지 못한다. 바깥 누르기는 DialogLayout에서 처리한다.
        properties = DialogProperties(
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        SetUpModalWindow()

        DialogLayout(
            title = title,
            description = description,
            icon = icon,
            onEmptyAreaTap = { if (dismissOnClickOutside) onDismissRequest() },
            snackbarHostState = snackbarHostState,
            buttons = buttons,
            modifier = modifier,
            content = content,
        )
    }
}

/** 화면 전체를 쓰는 창의 안쪽. 다이얼로그 면은 키보드를 뺀 공간의 가운데에 놓인다. */
@Composable
internal fun DialogLayout(
    title: String,
    description: String?,
    icon: Painter?,
    onEmptyAreaTap: () -> Unit,
    snackbarHostState: SnackbarHostState?,
    buttons: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable (ColumnScope.() -> Unit)? = null,
) {
    DialogAboveSnackbar(
        modifier = Modifier
            .fillMaxSize()
            .background(scrimColor)
            .onEmptyAreaTap(onEmptyAreaTap)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        dialog = {
            DialogSurface(title = title, modifier = modifier) {
                val centered = icon != null
                ModalBody(
                    title = title,
                    description = description,
                    icon = icon,
                    titleGap = if (centered) Spacing.space2 else Spacing.space1,
                    contentPadding = PaddingValues(
                        start = Spacing.space6,
                        top = Spacing.space6,
                        end = Spacing.space6,
                        bottom = Spacing.space4,
                    ),
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .fillMaxWidth(),
                    centered = centered,
                    content = content,
                )
                val buttonsModifier = Modifier
                    .fillMaxWidth()
                    .padding(start = Spacing.space6, end = Spacing.space6, bottom = Spacing.space6)
                if (centered) {
                    StackedButtons(modifier = buttonsModifier, buttons = buttons)
                } else {
                    FlowRow(
                        modifier = buttonsModifier,
                        horizontalArrangement = Arrangement.spacedBy(Spacing.space2, Alignment.End),
                        verticalArrangement = Arrangement.spacedBy(Spacing.space2),
                    ) {
                        buttons()
                    }
                }
            }
        },
        snackbar = {
            if (snackbarHostState != null) {
                SmartStepsSnackbarHost(snackbarHostState)
            }
        },
    )
}

/**
 * [snackbar]는 아래에, [dialog]는 가운데에 둔다.
 *
 * 스낵바가 나타나도 누르던 버튼이 움직이지 않도록 다이얼로그는 제자리에 두고, 겹칠 때만 겹치지 않을 만큼 올린다.
 */
@Composable
private fun DialogAboveSnackbar(
    dialog: @Composable () -> Unit,
    snackbar: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    Layout(contents = listOf(dialog, snackbar), modifier = modifier) { (dialogs, snackbars), constraints ->
        val width = constraints.maxWidth
        val height = constraints.maxHeight
        val margin = Spacing.space6.roundToPx()
        val message = snackbars.firstOrNull()?.measure(Constraints(maxWidth = width, maxHeight = height))
        // 스낵바의 높이에는 바깥 여백이 들어 있다.
        val bottomSpace = maxOf(margin, message?.height ?: 0)
        val surface = dialogs.first().measure(
            Constraints(
                maxWidth = (width - 2 * margin).coerceAtLeast(0),
                maxHeight = (height - margin - bottomSpace).coerceAtLeast(0),
            ),
        )

        layout(width, height) {
            val centered = (height - surface.height) / 2
            val lowest = height - bottomSpace - surface.height
            surface.place(x = (width - surface.width) / 2, y = minOf(centered, lowest))
            message?.place(x = (width - message.width) / 2, y = height - message.height)
        }
    }
}

@Composable
private fun DialogSurface(title: String, modifier: Modifier, content: @Composable ColumnScope.() -> Unit) {
    val shape = MaterialTheme.shapes.extraLarge
    Surface(
        modifier = modifier
            .widthIn(max = MaxWidth)
            .fillMaxWidth()
            .semantics { paneTitle = title }
            .dropShadow(shape, SmartStepsTheme.shadows.level3)
            .consumeTaps(),
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(content = content)
    }
}

@ModalPreviews
@Composable
private fun WheelDialogPreview() {
    DialogPreview(
        title = "키",
        description = "거리를 계산하는 데 써요.",
        buttons = { CancelAndConfirm("확인") },
    ) {
        SmartStepsWheelPicker(listOf(previewWheelColumn("키", (100..250).map { "$it" }, "170", "cm")))
    }
}

@ModalPreviews
@Composable
private fun DateDialogPreview() {
    DialogPreview(
        title = "날짜",
        description = "오늘까지의 기록만 고칠 수 있어요.",
        buttons = { CancelAndConfirm("확인") },
    ) {
        SmartStepsWheelPicker(dateWheelColumns())
    }
}

/** 저장에 실패해 창이 열린 채 메시지가 보이는 상태 */
@ModalPreviews
@Composable
private fun EditDialogWithSnackbarPreview() {
    DialogPreview(
        title = "걸음 수 편집",
        description = "거리, 칼로리, 시간도 함께 다시 계산해요.",
        buttons = { CancelAndConfirm("저장") },
        snackbarHostState = snackbarHostStateShowing(DISK_FULL_MESSAGE),
    ) {
        SmartStepsSelectField(label = "날짜", value = "2026년 12월 22일", onClick = {}, compact = true)
        SmartStepsTextField(
            value = "4,712",
            onValueChange = {},
            label = "걸음 수",
            unit = "걸음",
            textStyle = SmartStepsTheme.numbers.metric,
        )
    }
}

@ModalPreviews
@Composable
private fun ResetDialogPreview() {
    DialogPreview(
        title = "오늘 걸음 수를 초기화할까요?",
        description = "오늘 기록한 4,712걸음과 거리, 칼로리, 시간이 0이 돼요. 되돌릴 수 없어요.",
        buttons = {
            SmartStepsButton("취소", onClick = {}, style = SmartStepsButtonStyle.Text)
            SmartStepsButton("초기화", onClick = {}, style = SmartStepsButtonStyle.Danger)
        },
    )
}

@ModalPreviews
@Composable
private fun CenteredDialogPreview() {
    DialogPreview(
        title = "Smart Step을 끌까요?",
        description = "앱이 완전히 꺼지고, 백그라운드에서도 걸음을 세지 않아요.",
        icon = painterResource(R.drawable.ic_directions_walk),
        buttons = { SmartStepsButton("종료하기", onClick = {}) },
    )
}

@Composable
private fun CancelAndConfirm(confirmText: String) {
    SmartStepsButton("취소", onClick = {}, style = SmartStepsButtonStyle.Text)
    SmartStepsButton(confirmText, onClick = {})
}

@Composable
private fun DialogPreview(
    title: String,
    description: String,
    buttons: @Composable () -> Unit,
    icon: Painter? = null,
    snackbarHostState: SnackbarHostState? = null,
    content: @Composable (ColumnScope.() -> Unit)? = null,
) {
    PreviewScreen {
        DialogLayout(
            title = title,
            description = description,
            icon = icon,
            onEmptyAreaTap = {},
            snackbarHostState = snackbarHostState,
            buttons = buttons,
            content = content,
        )
    }
}
