package kr.co.mky.smartsteps.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import kr.co.mky.smartsteps.core.designsystem.R
import kr.co.mky.smartsteps.core.designsystem.theme.ControlSize
import kr.co.mky.smartsteps.core.designsystem.theme.SmartStepsTheme
import kr.co.mky.smartsteps.core.designsystem.theme.Spacing

private val ErrorIconSize = 16.dp

/**
 * [label]과 [contentDescription] 중 하나는 반드시 지정한다. 둘 다 없으면 스크린 리더가 용도를 읽을 수 없다.
 *
 * @param label 상자 위에 항상 보이는 이름
 * @param contentDescription 이름을 보여 주지 않는 필드의 용도. [label]이 있으면 쓰지 않는다.
 * @param unit 값 뒤에 보이는 단위
 * @param errorMessage `null`이 아니면 오류 상태로 표시한다.
 * @param maxLines 1이면 줄을 바꾸지 않는다.
 */
@Composable
fun SmartStepsTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    contentDescription: String? = null,
    placeholder: String? = null,
    unit: String? = null,
    errorMessage: String? = null,
    enabled: Boolean = true,
    maxLines: Int = 1,
    textStyle: TextStyle = MaterialTheme.typography.bodyLarge,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
) {
    val name = requireNotNull(label ?: contentDescription) { "label이나 contentDescription을 지정해야 한다" }
    val colors = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val contentColor = if (enabled) colors.onSurface else colors.onSurface.copy(alpha = DISABLED_CONTENT_ALPHA)

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.semantics {
            this.contentDescription = name
            if (errorMessage != null) error(errorMessage)
        },
        enabled = enabled,
        textStyle = textStyle.copy(color = contentColor),
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        singleLine = maxLines == 1,
        maxLines = maxLines,
        visualTransformation = visualTransformation,
        interactionSource = interactionSource,
        cursorBrush = SolidColor(if (errorMessage != null) colors.error else colors.primary),
    ) { innerTextField ->
        // 이름과 오류 문구도 이 안에 두어, 이름을 눌러도 입력이 시작되고 스크린 리더가 한 요소로 읽게 한다.
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.space1)) {
            if (label != null) {
                Text(
                    text = label,
                    modifier = Modifier.clearAndSetSemantics {},
                    color = contentColor,
                    style = MaterialTheme.typography.labelLarge,
                )
            }
            FieldBox(
                focused = focused,
                isError = errorMessage != null,
                enabled = enabled,
                containerColor = containerColor,
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    if (value.isEmpty() && placeholder != null) {
                        Text(
                            text = placeholder,
                            modifier = Modifier.align(Alignment.CenterStart),
                            color = if (enabled) colors.onSurfaceVariant else contentColor,
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }
                    innerTextField()
                }
                if (unit != null) {
                    Text(
                        text = unit,
                        color = if (enabled) colors.onSurfaceVariant else contentColor,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            }
            if (errorMessage != null) {
                ErrorText(errorMessage)
            }
        }
    }
}

@Composable
private fun FieldBox(
    focused: Boolean,
    isError: Boolean,
    enabled: Boolean,
    containerColor: Color,
    content: @Composable RowScope.() -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.small
    val borderColor = when {
        !enabled -> colors.onSurface.copy(alpha = DISABLED_CONTAINER_ALPHA)
        isError -> colors.error
        focused -> colors.primary
        else -> colors.outline
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = ControlSize.control)
            .background(containerColor, shape)
            .border(if (enabled && (isError || focused)) 2.dp else 1.dp, borderColor, shape)
            .padding(Spacing.space3),
        horizontalArrangement = Arrangement.spacedBy(Spacing.space2),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

@Composable
private fun ErrorText(message: String) {
    Row(
        // 필드의 오류로 이미 읽으므로 따로 읽지 않게 한다.
        modifier = Modifier.clearAndSetSemantics {},
        horizontalArrangement = Arrangement.spacedBy(Spacing.space1),
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_error),
            contentDescription = null,
            modifier = Modifier.size(ErrorIconSize),
            tint = MaterialTheme.colorScheme.error,
        )
        Text(
            text = message,
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

@ComponentPreviews
@Composable
private fun TextFieldPreview() {
    PreviewColumn {
        StepsField(value = "4,712")
        StepsField(value = "")
        StepsField(value = "4,712", enabled = false)
    }
}

@ComponentPreviews
@Composable
private fun TextFieldErrorPreview() {
    PreviewColumn {
        StepsField(value = "", errorMessage = "걸음 수를 입력해 주세요.")
        StepsField(value = "250,000", errorMessage = "100,000걸음까지 입력할 수 있어요.")
    }
}

/** 포커스는 대화형 모드에서 보인다. */
@ComponentPreviews
@Composable
private fun TextFieldFocusedPreview() {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }
    PreviewColumn {
        StepsField(value = "47", modifier = Modifier.focusRequester(focusRequester))
    }
}

/** AI 코치의 질문 입력. 이름을 보여 주지 않고 여러 줄을 쓴다. */
@ComponentPreviews
@Composable
private fun QuestionFieldPreview() {
    PreviewColumn {
        QuestionField(value = "")
        QuestionField(value = "이번 주에 가장 많이 걸은 날은 언제야? 다음 주에는 얼마나 걸으면 좋을까?")
    }
}

@Composable
private fun StepsField(
    value: String,
    modifier: Modifier = Modifier,
    errorMessage: String? = null,
    enabled: Boolean = true,
) {
    SmartStepsTextField(
        value = value,
        onValueChange = {},
        modifier = modifier,
        label = "걸음 수",
        placeholder = "예: 6,000",
        unit = "걸음",
        errorMessage = errorMessage,
        enabled = enabled,
        textStyle = SmartStepsTheme.numbers.metric,
    )
}

@Composable
private fun QuestionField(value: String) {
    SmartStepsTextField(
        value = value,
        onValueChange = {},
        contentDescription = "질문 입력",
        placeholder = "걸음에 대해 물어보세요",
        maxLines = 4,
        containerColor = MaterialTheme.colorScheme.background,
    )
}
