package kr.co.mky.smartsteps.core.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import assertk.assertThat
import assertk.assertions.isEmpty
import org.junit.jupiter.api.Test

class ColorContrastTest {

    @Test
    fun `라이트의 글자는 배경과 4_5배 이상 대비된다`() {
        assertThat(tooLow(textPairs(LightColorScheme, LightSmartStepsColors), minimum = 4.5)).isEmpty()
    }

    @Test
    fun `다크의 글자는 배경과 4_5배 이상 대비된다`() {
        assertThat(tooLow(textPairs(DarkColorScheme, DarkSmartStepsColors), minimum = 4.5)).isEmpty()
    }

    @Test
    fun `라이트의 뜻이 있는 그래픽은 맞닿는 색과 3배 이상 대비된다`() {
        assertThat(tooLow(graphicPairs(LightColorScheme, LightSmartStepsColors), minimum = 3.0)).isEmpty()
    }

    @Test
    fun `다크의 뜻이 있는 그래픽은 맞닿는 색과 3배 이상 대비된다`() {
        assertThat(tooLow(graphicPairs(DarkColorScheme, DarkSmartStepsColors), minimum = 3.0)).isEmpty()
    }

    private fun textPairs(material: ColorScheme, extra: SmartStepsColors): List<ColorPair> = with(material) {
        listOf(
            ColorPair("on-background", onBackground, background),
            ColorPair("on-primary", onPrimary, primary),
            ColorPair("on-primary-container", onPrimaryContainer, primaryContainer),
            ColorPair("on-error", onError, error),
            ColorPair("on-error-container", onErrorContainer, errorContainer),
            ColorPair("on-inverse-surface", inverseOnSurface, inverseSurface),
            ColorPair("inverse-primary", inversePrimary, inverseSurface),
            ColorPair("on-warning-container", extra.onWarningContainer, extra.warningContainer),
            ColorPair("on-success-container", extra.onSuccessContainer, extra.successContainer),
            ColorPair("on-info-container", extra.onInfoContainer, extra.infoContainer),
            ColorPair("on-field", extra.onField, extra.field),
        ) + surfaces().flatMap { (name, surface) ->
            listOf(
                ColorPair("on-surface / $name", onSurface, surface),
                ColorPair("on-surface-variant / $name", onSurfaceVariant, surface),
                ColorPair("primary / $name", primary, surface),
                ColorPair("error / $name", error, surface),
            )
        }
    }

    private fun graphicPairs(material: ColorScheme, extra: SmartStepsColors): List<ColorPair> = with(material) {
        listOf(
            ColorPair("progress / progress-track", extra.progress, extra.progressTrack),
            ColorPair("focus-ring / primary-container", extra.focusRing, primaryContainer),
            // 콜아웃 안의 버튼이 받는 포커스 테두리
            ColorPair("focus-ring / warning-container", extra.focusRing, extra.warningContainer),
            ColorPair("focus-ring / info-container", extra.focusRing, extra.infoContainer),
            // 일시정지한 진행률 막대
            ColorPair("outline / progress-track", outline, extra.progressTrack),
            ColorPair("on-field / field", extra.onField, extra.field),
        ) + surfaces().flatMap { (name, surface) ->
            listOf(
                ColorPair("progress / $name", extra.progress, surface),
                ColorPair("outline / $name", outline, surface),
                ColorPair("focus-ring / $name", extra.focusRing, surface),
            )
        }
    }

    private fun ColorScheme.surfaces() = listOf(
        "background" to background,
        "surface" to surface,
        "surface-container" to surfaceContainer,
        "surface-container-high" to surfaceContainerHigh,
    )

    /** 기준에 못 미치는 조합의 이름과 대비를 돌려준다. */
    private fun tooLow(pairs: List<ColorPair>, minimum: Double): List<String> =
        pairs.filter { it.contrast < minimum }.map { "${it.name}: ${it.contrast}" }

    private class ColorPair(val name: String, foreground: Color, background: Color) {
        val contrast: Double = run {
            val (dark, light) = listOf(foreground.luminance(), background.luminance()).sorted()
            (light + 0.05) / (dark + 0.05)
        }
    }
}
