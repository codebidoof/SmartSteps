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

/** 기본 상자의 최소 높이. 다이얼로그 안에서는 이보다 낮은 [ControlSize.control]을 쓴다. */
private val TallHeight = 64.dp

/** 값과 단위 사이의 간격 */
private val UnitGap = 3.dp

/**
 * 값을 직접 쓰지 않고 다이얼로그나 메뉴에서 고르는 필드.
 *
 * 이름을 위에, 현재 값을 담은 상자를 아래에 보여 준다. 고르는 화면은 포함하지 않으므로 [onClick]에서 직접 연다.
 * 스크린 리더는 "키, 170cm"처럼 이름, 값, 단위를 한 번에 읽는다.
 *
 * @param label 상자 위에 보여 줄 필드의 이름
 * @param value 현재 고른 값. 화면에 보일 형식으로 바꿔서 넘긴다. 예: `2026년 12월 22일`
 * @param onClick 상자를 누르면 호출된다. 이름을 누를 때는 호출되지 않는다.
 * @param modifier 이름과 상자를 묶은 전체 영역에 적용할 Modifier
 * @param unit 값 뒤에 작게 붙일 단위. 예: `cm`. `null`이면 값만 보여 준다.
 * @param compact 다이얼로그 안에서는 `true`로 두어 높이와 글자를 줄인다.
 * @param expanded 값을 고르는 메뉴가 열려 있는 동안 `true`. 테두리를 굵은 브랜드 색으로 바꾼다.
 * @param icon 상자 오른쪽 끝의 장식 아이콘. 스크린 리더는 읽지 않는다.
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
                // 글자 크기를 키워도 잘리지 않도록 높이를 고정하지 않고 최솟값만 정한다.
                modifier = Modifier
                    .heightIn(min = if (compact) ControlSize.control else TallHeight)
                    .padding(horizontal = Spacing.space4, vertical = Spacing.space2),
                horizontalArrangement = Arrangement.spacedBy(Spacing.space2),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // 값과 단위. 남는 너비를 모두 차지해 아이콘을 오른쪽 끝으로 밀고, 상자의 설명과 겹치지 않게 읽기에서 뺀다.
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clearAndSetSemantics {},
                    horizontalArrangement = Arrangement.spacedBy(UnitGap),
                ) {
                    Text(
                        text = value,
                        // 짧은 값에는 단위가 바로 붙고, 긴 값은 단위의 자리를 남기고 줄을 바꾼다.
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
