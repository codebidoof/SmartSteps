package kr.co.mky.smartsteps.core.designsystem.component

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusEventModifierNode
import androidx.compose.ui.focus.FocusState
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.unit.dp
import kr.co.mky.smartsteps.core.designsystem.theme.LocalSmartStepsColors

/** 포커스 테두리의 색. 지정하지 않으면 테마의 `focusRing`을 쓴다. 브랜드 색 면(`field`) 위에서는 `onField`로 바꾼다. */
val LocalFocusRingColor = compositionLocalOf { Color.Unspecified }

private val RingGap = 2.dp
private val RingWidth = 2.dp

/**
 * 키보드나 방향 키로 포커스를 받으면 요소 바깥에 테두리를 그린다. `clickable`이나 `focusable`보다 앞에 둔다.
 *
 * 테두리는 요소의 크기 밖에 그려지므로, 바로 바깥을 `clip`으로 자르면 보이지 않는다.
 */
fun Modifier.focusRing(shape: Shape): Modifier = this then FocusRingElement(shape)

private data class FocusRingElement(private val shape: Shape) : ModifierNodeElement<FocusRingNode>() {
    override fun create() = FocusRingNode(shape)

    override fun update(node: FocusRingNode) {
        node.shape = shape
        node.invalidateDraw()
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "focusRing"
        properties["shape"] = shape
    }
}

private class FocusRingNode(var shape: Shape) :
    Modifier.Node(),
    FocusEventModifierNode,
    DrawModifierNode,
    CompositionLocalConsumerModifierNode {

    private var isFocused = false

    override fun onFocusEvent(focusState: FocusState) {
        if (isFocused != focusState.isFocused) {
            isFocused = focusState.isFocused
            invalidateDraw()
        }
    }

    override fun ContentDrawScope.draw() {
        drawContent()
        if (!isFocused) return

        val color = currentValueOf(LocalFocusRingColor)
            .takeIf { it.isSpecified } ?: currentValueOf(LocalSmartStepsColors).focusRing
        val distance = (RingGap + RingWidth / 2).toPx()
        val ring = Path().apply {
            addRoundRect(shape.createOutline(size, layoutDirection, this@draw).expandedBy(distance))
        }
        drawPath(ring, color, style = Stroke(RingWidth.toPx()))
    }
}

/** 모서리의 중심을 유지한 채 바깥으로 넓힌다. 각진 모서리는 각진 채로 둔다. */
private fun Outline.expandedBy(distance: Float): RoundRect {
    val source = when (this) {
        is Outline.Rounded -> roundRect
        is Outline.Rectangle -> RoundRect(rect)
        is Outline.Generic -> RoundRect(bounds)
    }
    fun CornerRadius.expanded() =
        if (x > 0f && y > 0f) CornerRadius(x + distance, y + distance) else this
    return RoundRect(
        left = source.left - distance,
        top = source.top - distance,
        right = source.right + distance,
        bottom = source.bottom + distance,
        topLeftCornerRadius = source.topLeftCornerRadius.expanded(),
        topRightCornerRadius = source.topRightCornerRadius.expanded(),
        bottomRightCornerRadius = source.bottomRightCornerRadius.expanded(),
        bottomLeftCornerRadius = source.bottomLeftCornerRadius.expanded(),
    )
}
