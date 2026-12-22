package kr.co.mky.smartsteps.core.designsystem.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/** `full` 토큰은 `CircleShape`를 쓴다. */
internal val SmartStepsShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp), // sm
    small = RoundedCornerShape(6.dp), // md
    medium = RoundedCornerShape(8.dp), // lg
    large = RoundedCornerShape(12.dp), // xl
    extraLarge = RoundedCornerShape(12.dp), // xl
)
