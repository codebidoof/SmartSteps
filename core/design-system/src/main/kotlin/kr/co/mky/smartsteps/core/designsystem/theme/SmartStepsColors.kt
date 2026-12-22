package kr.co.mky.smartsteps.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/** Material의 `ColorScheme`에 자리가 없는 역할 색. 나머지 역할은 `MaterialTheme.colorScheme`에서 읽는다. */
@Immutable
data class SmartStepsColors(
    val warningContainer: Color,
    val onWarningContainer: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val infoContainer: Color,
    val onInfoContainer: Color,
    val focusRing: Color,
    val progress: Color,
    val progressTrack: Color,
    /** 번호표 뒤에 깔리는 브랜드 색 면 */
    val field: Color,
    val onField: Color,
)

internal val LightSmartStepsColors = SmartStepsColors(
    warningContainer = Palette.Amber100,
    onWarningContainer = Palette.Amber900,
    successContainer = Palette.Green100,
    onSuccessContainer = Palette.Green900,
    infoContainer = Palette.Sky100,
    onInfoContainer = Palette.Sky900,
    focusRing = Palette.Cobalt700,
    progress = Palette.Cobalt600,
    progressTrack = Palette.Neutral200,
    field = Palette.Cobalt600,
    onField = Palette.Neutral0,
)

internal val DarkSmartStepsColors = SmartStepsColors(
    warningContainer = Palette.Amber800,
    onWarningContainer = Palette.Amber100,
    successContainer = Palette.Green800,
    onSuccessContainer = Palette.Green100,
    infoContainer = Palette.Sky800,
    onInfoContainer = Palette.Sky100,
    focusRing = Palette.Cobalt200,
    progress = Palette.Cobalt300,
    progressTrack = Palette.Neutral700,
    field = Palette.Cobalt800,
    onField = Palette.Neutral0,
)
