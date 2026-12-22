package kr.co.mky.smartsteps.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kr.co.mky.smartsteps.core.designsystem.R
import kr.co.mky.smartsteps.core.designsystem.theme.Spacing

private val SheetMaxWidth = 560.dp

/** 창의 너비가 이 값을 넘으면 넓은 화면으로 본다. */
private val WideScreenThreshold = 600.dp

/** 넓은 화면에서 화면 아래와 시트 사이의 거리 */
private val WideBottomGap = Spacing.space6

private val HandleTop = Spacing.space3
private val HandleHeight = 4.dp
private val HandleWidth = 32.dp

/**
 * 제목, 설명, [content]는 길어지면 스크롤되고 [buttons]는 항상 아래에 보인다.
 *
 * @param onDismissRequest 시트가 닫히는 움직임이 끝난 뒤 불린다. 여기서 시트를 화면에서 없앤다.
 * @param buttons 너비를 채워 세로로 쌓는다.
 * @param icon 제목 위의 상자에 넣을 아이콘
 * @param dismissible `false`면 손잡이가 없고, 바깥 누르기, 밀기, 뒤로 가기로 닫히지 않는다.
 * @param snackbarHostState 시트가 열린 채 띄울 메시지를 보내는 곳. 화면의 스낵바 자리와 다른 상태를 넘긴다.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmartStepsBottomSheet(
    title: String,
    onDismissRequest: () -> Unit,
    buttons: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
    icon: Painter? = null,
    dismissible: Boolean = true,
    snackbarHostState: SnackbarHostState? = null,
    content: @Composable (ColumnScope.() -> Unit)? = null,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val windowWidth = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.width.toDp() }

    // Material 시트는 바깥에 스낵바를 둘 자리가 없다. 시트를 투명하게 하고 그 안에 스낵바와 시트 면을 쌓는다.
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        sheetState = sheetState,
        sheetMaxWidth = SheetMaxWidth,
        sheetGesturesEnabled = dismissible,
        shape = RectangleShape,
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onSurface,
        scrimColor = scrimColor,
        dragHandle = null,
        contentWindowInsets = { WindowInsets.safeDrawing.only(WindowInsetsSides.Top) },
        properties = ModalBottomSheetProperties(
            shouldDismissOnBackPress = dismissible,
            shouldDismissOnClickOutside = dismissible,
        ),
    ) {
        SetUpModalWindow()

        SheetLayout(
            title = title,
            description = description,
            icon = icon,
            wide = windowWidth > WideScreenThreshold,
            dismissible = dismissible,
            onEmptyAreaTap = {
                scope.launch { sheetState.hide() }.invokeOnCompletion {
                    if (!sheetState.isVisible) onDismissRequest()
                }
            },
            snackbarHostState = snackbarHostState,
            buttons = buttons,
            content = content,
        )
    }
}

/** 투명한 Material 시트의 안쪽. 스낵바와 시트 면을 세로로 쌓는다. */
@Composable
internal fun SheetLayout(
    title: String,
    description: String?,
    icon: Painter?,
    wide: Boolean,
    dismissible: Boolean,
    onEmptyAreaTap: () -> Unit,
    snackbarHostState: SnackbarHostState?,
    buttons: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable (ColumnScope.() -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(if (dismissible) Modifier.onEmptyAreaTap(onEmptyAreaTap) else Modifier),
    ) {
        if (snackbarHostState != null) {
            SmartStepsSnackbarHost(snackbarHostState)
        }
        SheetSurface(
            wide = wide,
            modifier = Modifier
                .weight(1f, fill = false)
                .then(if (wide) Modifier.bottomGap() else Modifier),
        ) {
            if (dismissible) {
                Handle(Modifier.align(Alignment.CenterHorizontally))
            }
            ModalBody(
                title = title,
                description = description,
                icon = icon,
                titleGap = Spacing.space2,
                contentPadding = PaddingValues(
                    start = Spacing.space6,
                    top = if (dismissible) Spacing.space8 - HandleTop - HandleHeight else Spacing.space8,
                    end = Spacing.space6,
                    bottom = Spacing.space4,
                ),
                modifier = Modifier.weight(1f, fill = false),
                content = content,
            )
            StackedButtons(
                modifier = Modifier.padding(start = Spacing.space6, end = Spacing.space6, bottom = Spacing.space8),
                buttons = buttons,
            )
        }
    }
}

@Composable
private fun SheetSurface(wide: Boolean, modifier: Modifier, content: @Composable ColumnScope.() -> Unit) {
    val allCorners = MaterialTheme.shapes.extraLarge
    val square = CornerSize(0.dp)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .consumeTaps(),
        shape = if (wide) allCorners else allCorners.copy(bottomStart = square, bottomEnd = square),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        // 배경은 화면 끝까지 이어지고 버튼만 내비게이션 바 위로 올라온다.
        Column(
            modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom)),
            content = content,
        )
    }
}

/** 띄운 만큼은 내비게이션 바와 이미 떨어져 있으므로 안쪽 여백에서 뺀다. */
private fun Modifier.bottomGap(): Modifier = this
    .padding(bottom = WideBottomGap)
    .consumeWindowInsets(PaddingValues(bottom = WideBottomGap))

@Composable
private fun Handle(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .padding(top = HandleTop)
            .size(width = HandleWidth, height = HandleHeight)
            .background(MaterialTheme.colorScheme.outline, CircleShape),
    )
}

@ModalPreviews
@Composable
private fun GoalSheetPreview() {
    SheetPreview(
        title = "하루 목표",
        description = "매일 걷고 싶은 걸음 수를 골라 주세요.",
        buttons = {
            SmartStepsButton("저장", onClick = {})
            SmartStepsButton("취소", onClick = {}, style = SmartStepsButtonStyle.Text)
        },
        snackbarHostState = snackbarHostStateShowing(DISK_FULL_MESSAGE),
    ) {
        SmartStepsWheelPicker(listOf(stepGoalWheelColumn()))
    }
}

@ModalPreviews
@Composable
private fun PermissionSheetPreview() {
    SheetPreview(
        title = "걸음을 세려면 신체 활동 권한이 필요해요",
        description = "휴대폰의 움직임 센서로 걸음을 세요. 권한이 없으면 걸음 수를 기록할 수 없어요.",
        icon = painterResource(R.drawable.ic_directions_walk),
        dismissible = false,
        buttons = { SmartStepsButton("접근 허용", onClick = {}) },
    )
}

@Composable
private fun SheetPreview(
    title: String,
    description: String,
    buttons: @Composable () -> Unit,
    icon: Painter? = null,
    dismissible: Boolean = true,
    snackbarHostState: SnackbarHostState? = null,
    content: @Composable (ColumnScope.() -> Unit)? = null,
) {
    PreviewScreen(Modifier.background(scrimColor)) {
        SheetLayout(
            title = title,
            description = description,
            icon = icon,
            wide = maxWidth > WideScreenThreshold,
            dismissible = dismissible,
            onEmptyAreaTap = {},
            snackbarHostState = snackbarHostState,
            buttons = buttons,
            modifier = Modifier.widthIn(max = SheetMaxWidth),
            content = content,
        )
    }
}
