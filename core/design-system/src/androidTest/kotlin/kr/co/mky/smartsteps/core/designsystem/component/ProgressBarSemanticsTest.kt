package kr.co.mky.smartsteps.core.designsystem.component

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.material3.MaterialTheme
import assertk.assertThat
import assertk.assertions.isBetween
import assertk.assertions.isEqualTo
import kr.co.mky.smartsteps.core.designsystem.theme.SmartStepsTheme
import org.junit.Rule
import org.junit.Test

class ProgressBarSemanticsTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    private var progress by mutableStateOf(0f)
    private var paused by mutableStateOf(false)
    private var fill = Color.Unspecified
    private var pausedFill = Color.Unspecified
    private var track = Color.Unspecified

    @Test
    fun overGoal_readsActualPercent() {
        show(progress = 1.18f)

        composeTestRule.onNodeWithContentDescription(LABEL)
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "118%"))
    }

    @Test
    fun fillsOnlyTheGivenFraction() {
        show(progress = 0f)
        assertThat(filledFractionOf(fill)).isEqualTo(0f)

        progress = 0.78f
        assertThat(filledFractionOf(fill)).isBetween(0.76f, 0.80f)

        progress = 1.18f
        assertThat(filledFractionOf(fill)).isEqualTo(1f)
    }

    @Test
    fun paused_keepsAmountAndChangesColor() {
        show(progress = 0.78f)

        paused = true

        assertThat(filledFractionOf(pausedFill)).isBetween(0.76f, 0.80f)
        assertThat(filledFractionOf(fill)).isEqualTo(0f)
    }

    private fun show(progress: Float) {
        this.progress = progress
        composeTestRule.setContent {
            SmartStepsTheme(darkTheme = false) {
                fill = SmartStepsTheme.colors.progress
                pausedFill = MaterialTheme.colorScheme.outline
                track = SmartStepsTheme.colors.progressTrack
                SmartStepsProgressBar(this.progress, contentDescription = LABEL, paused = paused)
            }
        }
    }

    /** 틈을 뺀 조각 가운데 [color]로 칠해진 비율 */
    private fun filledFractionOf(color: Color): Float {
        composeTestRule.waitForIdle()
        val pixels = composeTestRule.onNodeWithContentDescription(LABEL).captureToImage().toPixelMap()
        val row = (0 until pixels.width).map { pixels[it, pixels.height / 2] }
        val filled = row.count { it == color }
        return filled.toFloat() / row.count { it == fill || it == pausedFill || it == track }
    }

    private companion object {
        const val LABEL = "목표 진행률"
    }
}
