package kr.co.mky.smartsteps.core.designsystem.component

import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.DeviceConfigurationOverride
import androidx.compose.ui.test.FontScale
import androidx.compose.ui.test.ForcedSize
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.then
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.width
import androidx.lifecycle.lifecycleScope
import androidx.test.platform.app.InstrumentationRegistry
import assertk.assertThat
import assertk.assertions.isBetween
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isGreaterThanOrEqualTo
import assertk.assertions.isLessThan
import assertk.assertions.isLessThanOrEqualTo
import assertk.assertions.isTrue
import kotlinx.coroutines.launch
import kr.co.mky.smartsteps.core.designsystem.theme.SmartStepsTheme
import org.junit.Rule
import org.junit.Test

class ModalSurfacesTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    private var isOpen by mutableStateOf(true)
    private var confirms = 0

    @Test
    fun dialog_closesOnBack() {
        showDialog()

        pressBack()

        assertThat(isOpen).isFalse()
        composeTestRule.onNodeWithText("뒤 화면").assertIsDisplayed()
    }

    @Test
    fun dialog_closesOnOutsideTapWithoutConfirming() {
        showDialog(dismissOnClickOutside = true)

        tapOutside()

        assertThat(isOpen).isFalse()
        assertThat(confirms).isEqualTo(0)
    }

    @Test
    fun dialog_staysOpenOnOutsideTapWhenBlocked() {
        showDialog(dismissOnClickOutside = false)

        tapOutside()

        assertThat(isOpen).isTrue()
        composeTestRule.onNodeWithText(TITLE).assertIsDisplayed()
    }

    @Test
    fun dialog_staysOpenWhenItsOwnSurfaceIsTapped() {
        showDialog(dismissOnClickOutside = true)

        composeTestRule.onNodeWithText(TITLE).performTouchInput { click() }
        composeTestRule.waitForIdle()

        assertThat(isOpen).isTrue()
    }

    @Test
    fun dialog_announcesTitleAsPane() {
        showDialog()

        composeTestRule.onNode(SemanticsMatcher.expectValue(SemanticsProperties.PaneTitle, TITLE)).assertExists()
    }

    @Test
    fun sheet_closesOnBack() {
        showSheet()

        pressBack()

        assertThat(isOpen).isFalse()
    }

    @Test
    fun sheet_closesOnOutsideTap() {
        showSheet()

        tapOutside()

        assertThat(isOpen).isFalse()
        assertThat(confirms).isEqualTo(0)
    }

    @Test
    fun sheet_closesWhenSwipedDown() {
        showSheet()

        swipeSheetDown()

        assertThat(isOpen).isFalse()
    }

    @Test
    fun lockedSheet_ignoresBackOutsideTapAndSwipe() {
        showSheet(dismissible = false)
        val before = composeTestRule.onNodeWithText(TITLE).getUnclippedBoundsInRoot()

        pressBack()
        tapOutside()
        swipeSheetDown()

        assertThat(isOpen).isTrue()
        assertThat(composeTestRule.onNodeWithText(TITLE).getUnclippedBoundsInRoot()).isEqualTo(before)
        composeTestRule.onNodeWithText("저장").performClick()
        assertThat(confirms).isEqualTo(1)
    }

    @Test
    fun sheet_snackbarSitsAboveSheetAndCoversNothing() {
        val snackbars = SnackbarHostState()
        showSheet(snackbarHostState = snackbars)
        val saveBefore = composeTestRule.onNodeWithText("저장").getUnclippedBoundsInRoot()

        showSnackbar(snackbars)

        val message = composeTestRule.onNodeWithText(MESSAGE).assertIsDisplayed().getUnclippedBoundsInRoot()
        val title = composeTestRule.onNodeWithText(TITLE).assertIsDisplayed().getUnclippedBoundsInRoot()
        assertThat(message.bottom).isLessThanOrEqualTo(title.top)
        // 스낵바 때문에 시트가 움직이지 않는다.
        assertThat(composeTestRule.onNodeWithText("저장").getUnclippedBoundsInRoot()).isEqualTo(saveBefore)
        composeTestRule.onNodeWithText("저장").performClick()
        assertThat(confirms).isEqualTo(1)
    }

    @Test
    fun sheet_tapNextToSnackbarClosesButSnackbarItselfDoesNot() {
        val snackbars = SnackbarHostState()
        showSheet(snackbarHostState = snackbars)
        showSnackbar(snackbars)

        composeTestRule.onNodeWithText(MESSAGE).performTouchInput { click() }
        composeTestRule.waitForIdle()
        assertThat(isOpen).isTrue()

        // 스낵바와 시트 사이의 투명한 여백
        composeTestRule.onNodeWithText(MESSAGE).performTouchInput { click(Offset(centerX, bottom + 20.dp.toPx())) }
        composeTestRule.waitForIdle()
        assertThat(isOpen).isFalse()
    }

    @Test
    fun dialog_snackbarSitsBelowButtons() {
        val snackbars = SnackbarHostState()
        showDialog(snackbarHostState = snackbars)

        showSnackbar(snackbars)

        val message = composeTestRule.onNodeWithText(MESSAGE).assertIsDisplayed().getUnclippedBoundsInRoot()
        val save = composeTestRule.onNodeWithText("저장").assertIsDisplayed().getUnclippedBoundsInRoot()
        assertThat(message.top).isGreaterThanOrEqualTo(save.bottom)
        composeTestRule.onNodeWithText("저장").performClick()
        assertThat(confirms).isEqualTo(1)
    }

    @Test
    fun dialog_staysInPlaceWhenSnackbarFits() {
        val snackbars = SnackbarHostState()
        showDialog(snackbarHostState = snackbars)
        val before = composeTestRule.onNodeWithText("저장").getUnclippedBoundsInRoot()

        showSnackbar(snackbars)

        composeTestRule.onNodeWithText(MESSAGE).assertIsDisplayed()
        assertThat(composeTestRule.onNodeWithText("저장").getUnclippedBoundsInRoot()).isEqualTo(before)
    }

    @Test
    fun tallDialog_movesUpOnlyToClearSnackbar() {
        val snackbars = SnackbarHostState()
        setSizedContent(DpSize(360.dp, 640.dp)) {
            DialogLayout(
                title = TITLE,
                description = null,
                icon = null,
                onEmptyAreaTap = {},
                snackbarHostState = snackbars,
                buttons = { SaveButton() },
                content = { Box(Modifier.height(320.dp)) },
            )
        }
        val before = composeTestRule.onNodeWithText("저장").getUnclippedBoundsInRoot()

        showSnackbar(snackbars)

        val message = composeTestRule.onNodeWithText(MESSAGE).assertIsDisplayed().getUnclippedBoundsInRoot()
        val save = composeTestRule.onNodeWithText("저장").assertIsDisplayed().getUnclippedBoundsInRoot()
        assertThat(save.top).isLessThan(before.top)
        assertThat(message.top).isGreaterThanOrEqualTo(save.bottom)
    }

    @Test
    fun longSheet_scrollsContentAndKeepsButtons() {
        setSizedContent(DpSize(360.dp, 640.dp), fontScale = 2f) {
            SheetLayout(
                title = TITLE,
                description = LONG_TEXT,
                icon = null,
                wide = false,
                dismissible = true,
                onEmptyAreaTap = {},
                snackbarHostState = null,
                buttons = { SaveButton() },
                content = { Text("마지막 줄") },
            )
        }

        composeTestRule.onNodeWithText("저장").assertIsDisplayed()
        composeTestRule.onNodeWithText("마지막 줄").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("저장").assertIsDisplayed().performClick()
        assertThat(confirms).isEqualTo(1)
    }

    @Test
    fun longDialog_scrollsContentAndKeepsButtons() {
        setSizedContent(DpSize(360.dp, 640.dp), fontScale = 2f) {
            DialogLayout(
                title = TITLE,
                description = LONG_TEXT,
                icon = null,
                onEmptyAreaTap = {},
                snackbarHostState = null,
                buttons = { SaveButton() },
                content = { Text("마지막 줄") },
            )
        }

        composeTestRule.onNodeWithText("마지막 줄").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("저장").assertIsDisplayed()
    }

    @Test
    fun dialogButtons_wrapToNextLineWhenTheyDoNotFit() {
        setSizedContent(DpSize(320.dp, 640.dp), fontScale = 2f) {
            DialogLayout(
                title = TITLE,
                description = null,
                icon = null,
                onEmptyAreaTap = {},
                snackbarHostState = null,
                buttons = {
                    SmartStepsButton("버리기", onClick = {}, style = SmartStepsButtonStyle.Text)
                    SmartStepsButton("계속 수정하기", onClick = {})
                },
            )
        }

        val first = composeTestRule.onNodeWithText("버리기").assertIsDisplayed().getUnclippedBoundsInRoot()
        val second = composeTestRule.onNodeWithText("계속 수정하기").assertIsDisplayed().getUnclippedBoundsInRoot()
        assertThat(second.top).isGreaterThanOrEqualTo(first.bottom)
    }

    @Test
    fun wideSheet_is560dpCenteredAnd24dpAboveBottom() {
        setSizedContent(DpSize(820.dp, 700.dp)) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
                TestSheetLayout(wide = true, modifier = Modifier.widthIn(max = 560.dp))
            }
        }

        val save = composeTestRule.onNodeWithText("저장").getUnclippedBoundsInRoot()
        // 좌우 여백 24dp씩을 뺀 너비
        assertThat(save.width.value).isBetween(511f, 513f)
        assertThat(save.left.value).isBetween(153f, 155f)
        assertThat((700.dp - save.bottom).value).isGreaterThanOrEqualTo(24f + 32f - 1f)
    }

    @Test
    fun phoneSheet_fillsWidthAndTouchesBottom() {
        setSizedContent(DpSize(390.dp, 700.dp)) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
                TestSheetLayout(wide = false, modifier = Modifier.widthIn(max = 560.dp))
            }
        }

        val save = composeTestRule.onNodeWithText("저장").getUnclippedBoundsInRoot()
        assertThat(save.width.value).isBetween(341f, 343f)
        assertThat(save.left.value).isBetween(23f, 25f)
    }

    private fun showDialog(dismissOnClickOutside: Boolean = true, snackbarHostState: SnackbarHostState? = null) {
        composeTestRule.setContent {
            SmartStepsTheme {
                Text("뒤 화면")
                if (isOpen) {
                    SmartStepsDialog(
                        title = TITLE,
                        description = "매일 걷고 싶은 걸음 수를 골라 주세요.",
                        onDismissRequest = { isOpen = false },
                        dismissOnClickOutside = dismissOnClickOutside,
                        snackbarHostState = snackbarHostState,
                        buttons = { SaveButton() },
                    )
                }
            }
        }
        composeTestRule.waitForIdle()
    }

    private fun showSheet(dismissible: Boolean = true, snackbarHostState: SnackbarHostState? = null) {
        composeTestRule.setContent {
            SmartStepsTheme {
                Text("뒤 화면")
                if (isOpen) {
                    SmartStepsBottomSheet(
                        title = TITLE,
                        description = "매일 걷고 싶은 걸음 수를 골라 주세요.",
                        onDismissRequest = { isOpen = false },
                        dismissible = dismissible,
                        snackbarHostState = snackbarHostState,
                        buttons = { SaveButton() },
                    )
                }
            }
        }
        composeTestRule.waitForIdle()
    }

    @Composable
    private fun TestSheetLayout(wide: Boolean, modifier: Modifier) {
        SheetLayout(
            title = TITLE,
            description = null,
            icon = null,
            wide = wide,
            dismissible = true,
            onEmptyAreaTap = {},
            snackbarHostState = null,
            buttons = { SaveButton() },
            modifier = modifier,
        )
    }

    @Composable
    private fun SaveButton() = SmartStepsButton("저장", onClick = { confirms++ })

    private fun setSizedContent(size: DpSize, fontScale: Float = 1f, content: @Composable () -> Unit) {
        composeTestRule.setContent {
            DeviceConfigurationOverride(
                DeviceConfigurationOverride.ForcedSize(size) then DeviceConfigurationOverride.FontScale(fontScale),
            ) {
                SmartStepsTheme(content = content)
            }
        }
    }

    private fun showSnackbar(state: SnackbarHostState) {
        composeTestRule.runOnUiThread {
            composeTestRule.activity.lifecycleScope.launch { state.showSnackbar(MESSAGE) }
        }
        composeTestRule.mainClock.advanceTimeBy(500)
        composeTestRule.waitForIdle()
    }

    private fun pressBack() {
        // 연 창이 포커스를 받기 전에 누르면 뒤 화면이 키를 받는다.
        composeTestRule.waitUntil(timeoutMillis = 30_000) { !composeTestRule.activity.hasWindowFocus() }
        InstrumentationRegistry.getInstrumentation().sendKeyDownUpSync(KeyEvent.KEYCODE_BACK)
        composeTestRule.waitForIdle()
    }

    private fun tapOutside() {
        composeTestRule.onNode(isDialog()).performTouchInput { click(Offset(centerX, height * 0.12f)) }
        composeTestRule.waitForIdle()
    }

    private fun swipeSheetDown() {
        composeTestRule.onNodeWithText(TITLE).performTouchInput {
            swipeDown(startY = centerY, endY = centerY + 400.dp.toPx(), durationMillis = 150)
        }
        composeTestRule.waitForIdle()
    }

    private companion object {
        const val TITLE = "하루 목표"
        const val MESSAGE = "저장 공간이 부족해요. 공간을 비운 뒤 다시 시도해 주세요."
        val LONG_TEXT = "휴대폰의 움직임 센서로 걸음을 세요. 권한이 없으면 걸음 수를 기록할 수 없어요. ".repeat(8)
    }
}
