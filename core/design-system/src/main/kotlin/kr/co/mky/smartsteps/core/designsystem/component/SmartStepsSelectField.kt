package kr.co.mky.smartsteps.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kr.co.mky.smartsteps.core.designsystem.R
import kr.co.mky.smartsteps.core.designsystem.theme.ControlSize
import kr.co.mky.smartsteps.core.designsystem.theme.Spacing

private val TallHeight = 64.dp
private val UnitGap = 3.dp

/**
 * 값을 직접 쓰지 않고 다이얼로그나 메뉴에서 고르는 필드.
 *
 * @param compact 다이얼로그 안에서는 `true`로 두어 높이와 글자를 줄인다.
 * @param expanded 값을 고르는 메뉴가 열려 있는 동안 `true`
 */
@Composable
fun SmartStepsSelectField(
    label: String,
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    unit: String? = null,
    compact: Boolean = false,
    expanded: Boolean = false,
    icon: Painter = painterResource(R.drawable.ic_arrow_drop_down),
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    val shape = MaterialTheme.shapes.small

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(Spacing.space1)) {
        // 상자가 이름과 값을 함께 읽으므로 따로 읽지 않게 한다.
        Text(
            text = label,
            modifier = Modifier.clearAndSetSemantics {},
            style = typography.labelLarge,
        )
        Surface(
            onClick = onClick,
            modifier = Modifier
                .fillMaxWidth()
                .focusRing(shape)
                .semantics {
                    contentDescription = "$label, $value${unit.orEmpty()}"
                    role = Role.DropdownList
                },
            shape = shape,
            color = colors.surface,
            contentColor = colors.onSurface,
            border = if (expanded) BorderStroke(2.dp, colors.primary) else BorderStroke(1.dp, colors.outline),
        ) {
            Row(
                modifier = Modifier
                    .heightIn(min = if (compact) ControlSize.control else TallHeight)
                    .padding(horizontal = Spacing.space4, vertical = Spacing.space2),
                horizontalArrangement = Arrangement.spacedBy(Spacing.space2),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clearAndSetSemantics {},
                    horizontalArrangement = Arrangement.spacedBy(UnitGap),
                ) {
                    Text(
                        text = value,
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .alignByBaseline(),
                        style = if (compact) typography.bodyLarge else typography.titleLarge,
                    )
                    if (unit != null) {
                        Text(
                            text = unit,
                            modifier = Modifier.alignByBaseline(),
                            color = colors.onSurfaceVariant,
                            style = typography.bodyMedium,
                        )
                    }
                }
                Icon(painter = icon, contentDescription = null, tint = colors.onSurfaceVariant)
            }
        }
    }
}

@ComponentPreviews
@Composable
private fun SelectFieldPreview() {
    PreviewColumn {
        SmartStepsSelectField(label = "성별", value = "여성", onClick = {})
        SmartStepsSelectField(label = "성별", value = "여성", onClick = {}, expanded = true)
        SmartStepsSelectField(label = "키", value = "170", unit = "cm", onClick = {})
        SmartStepsSelectField(label = "키", value = "5ft 7in", onClick = {})
        SmartStepsSelectField(label = "날짜", value = "2026년 12월 22일", onClick = {}, compact = true)
    }
}
