package kr.co.mky.smartsteps.core.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/** `docs/design/tokens.json`의 원색. 화면에서는 원색 대신 역할 색을 쓴다. */
internal object Palette {
    val Neutral0 = Color(0xFFFFFFFF)
    val Neutral50 = Color(0xFFF3F5FB)
    val Neutral100 = Color(0xFFE6EAF5)
    val Neutral200 = Color(0xFFD0D7E8)
    val Neutral300 = Color(0xFFB3BDD3)
    val Neutral400 = Color(0xFF8792AD)
    val Neutral500 = Color(0xFF5F6A86)
    val Neutral600 = Color(0xFF465069)
    val Neutral700 = Color(0xFF343D54)
    val Neutral800 = Color(0xFF212940)
    val Neutral850 = Color(0xFF192034)
    val Neutral900 = Color(0xFF121828)
    val Neutral950 = Color(0xFF0B0F1B)

    val Cobalt100 = Color(0xFFDBE6FF)
    val Cobalt200 = Color(0xFFB5CAFF)
    val Cobalt300 = Color(0xFF86A8FF)
    val Cobalt600 = Color(0xFF1F4FE0)
    val Cobalt700 = Color(0xFF153BB3)
    val Cobalt800 = Color(0xFF143294)
    val Cobalt900 = Color(0xFF0C1F5C)

    val Red100 = Color(0xFFFDE3E1)
    val Red300 = Color(0xFFF4A29B)
    val Red600 = Color(0xFFB42318)
    val Red800 = Color(0xFF7A1810)
    val Red900 = Color(0xFF4D0F0A)

    val Amber100 = Color(0xFFFDF0D0)
    val Amber800 = Color(0xFF6B4A07)
    val Amber900 = Color(0xFF3D2A04)

    val Green100 = Color(0xFFD6F5E0)
    val Green800 = Color(0xFF1D5631)
    val Green900 = Color(0xFF10331C)

    val Sky100 = Color(0xFFDCEBFB)
    val Sky800 = Color(0xFF1B3F73)
    val Sky900 = Color(0xFF0F2645)
}

/*
 * Material의 역할 48개를 모두 지정한다. 빠뜨린 역할에는 Material의 기본 보라 계열이 들어간다.
 * "디자인에 없는 역할"은 기본 컴포넌트가 쓸 때를 위해 가까운 디자인 색으로 채운 값이다.
 */

internal val LightColorScheme: ColorScheme = lightColorScheme(
    primary = Palette.Cobalt600,
    onPrimary = Palette.Neutral0,
    primaryContainer = Palette.Cobalt100,
    onPrimaryContainer = Palette.Cobalt900,
    inversePrimary = Palette.Cobalt300,
    background = Palette.Neutral50,
    onBackground = Palette.Neutral900,
    surface = Palette.Neutral0,
    onSurface = Palette.Neutral900,
    onSurfaceVariant = Palette.Neutral600,
    surfaceContainer = Palette.Neutral100,
    surfaceContainerHigh = Palette.Neutral0,
    inverseSurface = Palette.Neutral800,
    inverseOnSurface = Palette.Neutral50,
    error = Palette.Red600,
    onError = Palette.Neutral0,
    errorContainer = Palette.Red100,
    onErrorContainer = Palette.Red900,
    outline = Palette.Neutral500,
    outlineVariant = Palette.Neutral200,
    scrim = Palette.Neutral950,

    // 디자인에 없는 역할
    secondary = Palette.Cobalt600,
    onSecondary = Palette.Neutral0,
    secondaryContainer = Palette.Cobalt100,
    onSecondaryContainer = Palette.Cobalt900,
    tertiary = Palette.Cobalt600,
    onTertiary = Palette.Neutral0,
    tertiaryContainer = Palette.Cobalt100,
    onTertiaryContainer = Palette.Cobalt900,
    surfaceTint = Palette.Cobalt600,
    surfaceVariant = Palette.Neutral100,
    surfaceDim = Palette.Neutral100,
    surfaceBright = Palette.Neutral0,
    surfaceContainerLowest = Palette.Neutral0,
    surfaceContainerLow = Palette.Neutral0,
    surfaceContainerHighest = Palette.Neutral100,
    primaryFixed = Palette.Cobalt100,
    primaryFixedDim = Palette.Cobalt200,
    onPrimaryFixed = Palette.Cobalt900,
    onPrimaryFixedVariant = Palette.Cobalt800,
    secondaryFixed = Palette.Cobalt100,
    secondaryFixedDim = Palette.Cobalt200,
    onSecondaryFixed = Palette.Cobalt900,
    onSecondaryFixedVariant = Palette.Cobalt800,
    tertiaryFixed = Palette.Cobalt100,
    tertiaryFixedDim = Palette.Cobalt200,
    onTertiaryFixed = Palette.Cobalt900,
    onTertiaryFixedVariant = Palette.Cobalt800,
)

internal val DarkColorScheme: ColorScheme = darkColorScheme(
    primary = Palette.Cobalt300,
    onPrimary = Palette.Cobalt900,
    primaryContainer = Palette.Cobalt800,
    onPrimaryContainer = Palette.Cobalt100,
    inversePrimary = Palette.Cobalt600,
    background = Palette.Neutral950,
    onBackground = Palette.Neutral100,
    surface = Palette.Neutral900,
    onSurface = Palette.Neutral100,
    onSurfaceVariant = Palette.Neutral300,
    surfaceContainer = Palette.Neutral850,
    surfaceContainerHigh = Palette.Neutral800,
    inverseSurface = Palette.Neutral100,
    inverseOnSurface = Palette.Neutral900,
    error = Palette.Red300,
    onError = Palette.Red900,
    errorContainer = Palette.Red800,
    onErrorContainer = Palette.Red100,
    outline = Palette.Neutral400,
    outlineVariant = Palette.Neutral700,
    scrim = Palette.Neutral950,

    // 디자인에 없는 역할
    secondary = Palette.Cobalt300,
    onSecondary = Palette.Cobalt900,
    secondaryContainer = Palette.Cobalt800,
    onSecondaryContainer = Palette.Cobalt100,
    tertiary = Palette.Cobalt300,
    onTertiary = Palette.Cobalt900,
    tertiaryContainer = Palette.Cobalt800,
    onTertiaryContainer = Palette.Cobalt100,
    surfaceTint = Palette.Cobalt300,
    surfaceVariant = Palette.Neutral850,
    surfaceDim = Palette.Neutral850,
    surfaceBright = Palette.Neutral900,
    surfaceContainerLowest = Palette.Neutral900,
    surfaceContainerLow = Palette.Neutral900,
    surfaceContainerHighest = Palette.Neutral850,
    primaryFixed = Palette.Cobalt100,
    primaryFixedDim = Palette.Cobalt200,
    onPrimaryFixed = Palette.Cobalt900,
    onPrimaryFixedVariant = Palette.Cobalt800,
    secondaryFixed = Palette.Cobalt100,
    secondaryFixedDim = Palette.Cobalt200,
    onSecondaryFixed = Palette.Cobalt900,
    onSecondaryFixedVariant = Palette.Cobalt800,
    tertiaryFixed = Palette.Cobalt100,
    tertiaryFixedDim = Palette.Cobalt200,
    onTertiaryFixed = Palette.Cobalt900,
    onTertiaryFixedVariant = Palette.Cobalt800,
)
