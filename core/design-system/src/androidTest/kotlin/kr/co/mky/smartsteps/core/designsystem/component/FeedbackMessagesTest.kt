package kr.co.mky.smartsteps.core.designsystem.component

import androidx.activity.ComponentActivity
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.DeviceConfigurationOverride
import androidx.compose.ui.test.FontScale
import androidx.compose.ui.test.ForcedSize
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.then
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.width
import androidx.lifecycle.lifecycleScope
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isGreaterThan
import assertk.assertions.isGreaterThanOrEqualTo
import kotlinx.coroutines.launch
import kr.co.mky.smartsteps.core.designsystem.R
import kr.co.mky.smartsteps.core.designsystem.theme.SmartStepsTheme
import org.junit.Rule
import org.junit.Test

class FeedbackMessagesTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    private val polite = SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite)
    private var clicks = 0

    @Test
    fun snackbar_disappearsAfterFourSeconds() {
        val state = showSnackbars("개인 설정을 저장했어요.")

        composeTestRule.mainClock.advanceTimeBy(3_500)
        composeTestRule.onNodeWithText("개인 설정을 저장했어요.").assertIsDisplayed()

        composeTestRule.mainClock.advanceTimeBy(1_500)
        composeTestRule.onNodeWithText("개인 설정을 저장했어요.").assertDoesNotExist()
        assertThat(state.currentSnackbarData).isEqualTo(null)
    }

    @Test
    fun secondSnackbar_waitsForFirst() {
        showSnackbars("첫 메시지", "두 번째 메시지")

        composeTestRule.mainClock.advanceTimeBy(1_000)
        composeTestRule.onNodeWithText("첫 메시지").assertIsDisplayed()
        composeTestRule.onNodeWithText("두 번째 메시지").assertDoesNotExist()

        composeTestRule.mainClock.advanceTimeBy(4_000)
        composeTestRule.onNodeWithText("첫 메시지").assertDoesNotExist()
        composeTestRule.onNodeWithText("두 번째 메시지").assertIsDisplayed()
    }

    @Test
    fun snackbar_isAnnounced() {
        showSnackbars("개인 설정을 저장했어요.")
        composeTestRule.mainClock.advanceTimeBy(500)

        composeTestRule.onNode(hasText("개인 설정을 저장했어요.") and hasAnyAncestor(polite), useUnmergedTree = true)
            .assertExists()
    }

    @Test
    fun callout_isAnnouncedWithTitleAndMessage() {
        composeTestRule.setContent { SmartStepsTheme { PermissionCallout(withAction = false) } }

        composeTestRule.onNodeWithText(TITLE).assert(polite).assertTextContains(MESSAGE)
    }

    @Test
    fun calloutAction_runsOnce() {
        composeTestRule.setContent { SmartStepsTheme { PermissionCallout(withAction = true) } }

        composeTestRule.onNodeWithText("설정 열기").performClick()

        assertThat(clicks).isEqualTo(1)
    }

    @Test
    fun calloutWithoutAction_usesFullWidth() {
        setSizedContent(fontScale = 1f, withAction = false)
        val message = composeTestRule.onNodeWithText(TITLE).getUnclippedBoundsInRoot()

        // 좌우 여백 16dp씩, 아이콘 24dp, 간격 12dp를 뺀 나머지
        assertThat(message.width.value).isGreaterThan(290f)
    }

    @Test
    fun largeFontCallout_movesActionBelowText() {
        setSizedContent(fontScale = 2f, withAction = true)

        val text = composeTestRule.onNodeWithText(TITLE).assertIsDisplayed().getUnclippedBoundsInRoot()
        val action = composeTestRule.onNodeWithText("설정 열기").assertIsDisplayed().getUnclippedBoundsInRoot()
        assertThat(action.top).isGreaterThanOrEqualTo(text.bottom)
    }

    private fun setSizedContent(fontScale: Float, withAction: Boolean) {
        composeTestRule.setContent {
            DeviceConfigurationOverride(
                DeviceConfigurationOverride.ForcedSize(DpSize(360.dp, 640.dp)) then
                    DeviceConfigurationOverride.FontScale(fontScale),
            ) {
                SmartStepsTheme { PermissionCallout(withAction) }
            }
        }
    }

    @Composable
    private fun PermissionCallout(withAction: Boolean) {
        SmartStepsCallout(
            title = TITLE,
            message = MESSAGE,
            style = SmartStepsCalloutStyle.Warning,
            icon = painterResource(R.drawable.ic_error),
            action = if (withAction) SmartStepsCalloutAction("설정 열기", onClick = { clicks++ }) else null,
        )
    }

    /** 시간을 직접 흘려보내며 확인하도록 시계를 멈춰 둔다. */
    private fun showSnackbars(vararg messages: String): SnackbarHostState {
        val state = SnackbarHostState()
        composeTestRule.setContent { SmartStepsTheme { SmartStepsSnackbarHost(state) } }
        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.runOnUiThread {
            messages.forEach { message ->
                composeTestRule.activity.lifecycleScope.launch { state.showSnackbar(message) }
            }
        }
        composeTestRule.mainClock.advanceTimeByFrame()
        return state
    }

    private companion object {
        const val TITLE = "신체 활동 권한이 꺼져 있어요"
        const val MESSAGE = "다시 켜야 걸음을 셀 수 있어요."
    }
}
