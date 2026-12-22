package kr.co.mky.smartsteps.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

internal val LocalSmartStepsColors = staticCompositionLocalOf<SmartStepsColors> { missingTheme() }
private val LocalSmartStepsNumbers = staticCompositionLocalOf<SmartStepsNumbers> { missingTheme() }
private val LocalSmartStepsShadows = staticCompositionLocalOf<SmartStepsShadows> { missingTheme() }

/**
 * 앱의 모든 화면을 감싸는 테마.
 *
 * Material에 있는 역할은 `MaterialTheme`에서, 그 밖의 색, 숫자 글자 스타일, 그림자는 [SmartStepsTheme] 객체에서 읽는다.
 */
@Composable
fun SmartStepsTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalSmartStepsColors provides if (darkTheme) DarkSmartStepsColors else LightSmartStepsColors,
        LocalSmartStepsNumbers provides DefaultSmartStepsNumbers,
        LocalSmartStepsShadows provides if (darkTheme) DarkSmartStepsShadows else LightSmartStepsShadows,
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
            shapes = SmartStepsShapes,
            typography = SmartStepsTypography,
            content = content,
        )
    }
}

object SmartStepsTheme {
    val colors: SmartStepsColors
        @Composable @ReadOnlyComposable get() = LocalSmartStepsColors.current

    val numbers: SmartStepsNumbers
        @Composable @ReadOnlyComposable get() = LocalSmartStepsNumbers.current

    val shadows: SmartStepsShadows
        @Composable @ReadOnlyComposable get() = LocalSmartStepsShadows.current
}

private fun missingTheme(): Nothing = error("SmartStepsTheme으로 감싸지 않은 화면에서 테마 값을 읽었다")
