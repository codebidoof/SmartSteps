package kr.co.mky.smartsteps.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp

/** `docs/design/tokens.json`의 `elevation`. `Modifier.dropShadow`에 넘긴다. */
@Immutable
data class SmartStepsShadows(
    val level1: Shadow,
    val level2: Shadow,
    val level3: Shadow,
)

private val LightShadowColor = Color(0xFF0C1848)
private val DarkShadowColor = Color(0xFF000000)

internal val LightSmartStepsShadows = SmartStepsShadows(
    level1 = shadow(y = 1.dp, blur = 2.dp, LightShadowColor, alpha = 0.08f),
    level2 = shadow(y = 4.dp, blur = 14.dp, LightShadowColor, alpha = 0.10f),
    level3 = shadow(y = 12.dp, blur = 32.dp, LightShadowColor, alpha = 0.18f),
)

internal val DarkSmartStepsShadows = SmartStepsShadows(
    level1 = shadow(y = 1.dp, blur = 2.dp, DarkShadowColor, alpha = 0.5f),
    level2 = shadow(y = 4.dp, blur = 14.dp, DarkShadowColor, alpha = 0.5f),
    level3 = shadow(y = 12.dp, blur = 32.dp, DarkShadowColor, alpha = 0.6f),
)

private fun shadow(y: Dp, blur: Dp, color: Color, alpha: Float) =
    Shadow(radius = blur, color = color, offset = DpOffset(0.dp, y), alpha = alpha)
