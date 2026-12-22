package kr.co.mky.smartsteps.core.designsystem.component

import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.DeviceConfigurationOverride
import androidx.compose.ui.test.FontScale
import androidx.compose.ui.test.ForcedSize
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.then
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isGreaterThanOrEqualTo
import assertk.assertions.isTrue
import kr.co.mky.smartsteps.core.designsystem.R
import kr.co.mky.smartsteps.core.designsystem.theme.SmartStepsTheme
import org.junit.Rule
import org.junit.Test

class InteractiveControlsTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    private var clicks = 0

    @Test
    fun iconButton_reactsOutsideIconWithin48dp() {
        setContent { SmartStepsIconButton(painterResource(R.drawable.ic_arrow_back), "메뉴 열기", onClick = { clicks++ }) }

        composeTestRule.onNodeWithContentDescription("메뉴 열기")
            .assertWidthIsAtLeast(48.dp)
            .assertHeightIsAtLeast(48.dp)
            .performTouchInput { click(Offset(centerX, 3.dp.toPx())) }

        assertThat(clicks).isEqualTo(1)
    }

    @Test
    fun shortTextButton_isAtLeast48dp() {
        setContent { SmartStepsButton("취소", onClick = {}, style = SmartStepsButtonStyle.Text) }

        composeTestRule.onNodeWithText("취소").assertWidthIsAtLeast(48.dp).assertHeightIsAtLeast(48.dp)
    }

    @Test
    fun disabledButtons_doNotRunActionAndAnnounceDisabled() {
        setContent {
            Column {
                SmartStepsButtonStyle.entries.forEach {
                    SmartStepsButton(it.name, onClick = { clicks++ }, style = it, enabled = false)
                }
                SmartStepsIconButton(
                    painterResource(R.drawable.ic_arrow_back),
                    "다음 주",
                    onClick = { clicks++ },
                    enabled = false,
                )
            }
        }

        SmartStepsButtonStyle.entries.forEach {
            composeTestRule.onNodeWithText(it.name).assertIsNotEnabled().performClick()
        }
        composeTestRule.onNodeWithContentDescription("다음 주").assertIsNotEnabled().performClick()

        assertThat(clicks).isEqualTo(0)
    }

    @Test
    fun tabKey_showsFocusRingAroundButton() {
        var ring = Color.Unspecified
        setContent {
            ring = SmartStepsTheme.colors.focusRing
            Box(Modifier.testTag("area").background(Color.White).padding(8.dp)) {
                SmartStepsButton("저장", onClick = {})
            }
        }
        assertThat(hasColor("area", ring)).isFalse()

        pressTab()

        composeTestRule.onNodeWithText("저장").assertIsFocused()
        assertThat(hasColor("area", ring)).isTrue()
    }

    @Test
    fun touch_doesNotShowFocusRing() {
        var ring = Color.Unspecified
        setContent {
            ring = SmartStepsTheme.colors.focusRing
            Box(Modifier.testTag("area").background(Color.White).padding(8.dp)) {
                SmartStepsButton("저장", onClick = { clicks++ })
            }
        }

        composeTestRule.onNodeWithText("저장").performClick()

        assertThat(clicks).isEqualTo(1)
        assertThat(hasColor("area", ring)).isFalse()
    }

    @Test
    fun topBarOnField_usesOnFieldColorForFocusRing() {
        var onField = Color.Unspecified
        setContent {
            onField = SmartStepsTheme.colors.onField
            Box(Modifier.testTag("area").background(SmartStepsTheme.colors.field)) {
                SmartStepsTopBar(title = null, onBackClick = {}, onField = true)
            }
        }
        val before = countColor("area", onField)

        pressTab()

        // 아이콘도 같은 색이므로, 테두리가 생긴 만큼 늘었는지 본다.
        assertThat(countColor("area", onField) - before).isGreaterThanOrEqualTo(200)
    }

    @Test
    fun topBar_backButtonRunsOnceAndTitleIsHeading() {
        setContent { SmartStepsTopBar(title = "개인 설정", onBackClick = { clicks++ }) }
        val back = composeTestRule.activity.getString(R.string.navigate_back)

        composeTestRule.onNodeWithText("개인 설정").assert(isHeading())
        composeTestRule.onNodeWithContentDescription(back).performClick()

        assertThat(clicks).isEqualTo(1)
        val backRight = composeTestRule.onNodeWithContentDescription(back).getUnclippedBoundsInRoot().right
        val titleLeft = composeTestRule.onNodeWithText("개인 설정").getUnclippedBoundsInRoot().left
        assertThat(titleLeft).isGreaterThanOrEqualTo(backRight)
    }

    @Test
    fun selectField_readsLabelAndValueTogetherAndIsClickable() {
        setContent { SmartStepsSelectField(label = "키", value = "170", unit = "cm", onClick = { clicks++ }) }

        composeTestRule.onNodeWithContentDescription("키, 170cm")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.DropdownList))
            .assertHasClickAction()
            .performClick()

        assertThat(clicks).isEqualTo(1)
    }

    @Test
    fun textField_keepsLabelAndTypedValue() {
        setContent {
            var value by remember { mutableStateOf("") }
            SmartStepsTextField(value, onValueChange = { value = it }, label = "걸음 수")
        }

        composeTestRule.onNodeWithContentDescription("걸음 수").performTextInput("4712")

        composeTestRule.onNodeWithContentDescription("걸음 수").assertTextContains("4712")
        composeTestRule.onNodeWithText("걸음 수", useUnmergedTree = true).assertDoesNotExist()
    }

    @Test
    fun tappingLabel_startsInput() {
        setContent { SmartStepsTextField("4712", onValueChange = {}, label = "걸음 수") }

        composeTestRule.onNodeWithContentDescription("걸음 수")
            .performTouchInput { click(Offset(10.dp.toPx(), 8.dp.toPx())) }
            .assertIsFocused()
    }

    @Test
    fun textFieldWithoutLabel_readsPurpose() {
        setContent {
            SmartStepsTextField("", onValueChange = {}, contentDescription = "질문 입력", placeholder = "걸음에 대해 물어보세요")
        }

        composeTestRule.onNodeWithContentDescription("질문 입력").assertIsDisplayed()
    }

    @Test
    fun textFieldError_isReadAndKeepsValue() {
        val message = "100,000걸음까지 입력할 수 있어요."
        setContent { SmartStepsTextField("250,000", onValueChange = {}, label = "걸음 수", errorMessage = message) }

        composeTestRule.onNodeWithContentDescription("걸음 수")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Error, message))
            .assertTextContains("250,000")
    }

    @Test
    fun largeFont_growsElements() {
        var labelHeight = 0.dp
        var bodyHeight = 0.dp
        composeTestRule.setContent {
            DeviceConfigurationOverride(
                DeviceConfigurationOverride.ForcedSize(DpSize(360.dp, 700.dp)) then
                    DeviceConfigurationOverride.FontScale(2f),
            ) {
                SmartStepsTheme {
                    with(LocalDensity.current) {
                        labelHeight = MaterialTheme.typography.labelLarge.lineHeight.toDp()
                        bodyHeight = MaterialTheme.typography.bodyLarge.lineHeight.toDp()
                    }
                    Column {
                        SmartStepsButton("저장", onClick = {})
                        SmartStepsSelectField(label = "날짜", value = "2026년 12월 22일", onClick = {}, compact = true)
                        SmartStepsTextField("4712", onValueChange = {}, label = "걸음 수")
                    }
                }
            }
        }

        // 글자 높이에 위아래 여백을 더한 만큼 커져야 글자가 잘리지 않는다.
        composeTestRule.onNodeWithText("저장").assertHeightIsAtLeast(labelHeight + 16.dp)
        composeTestRule.onNodeWithContentDescription("날짜, 2026년 12월 22일").assertHeightIsAtLeast(bodyHeight + 16.dp)
        composeTestRule.onNodeWithContentDescription("걸음 수").assertHeightIsAtLeast(bodyHeight + 24.dp)
    }

    private fun setContent(content: @Composable () -> Unit) {
        composeTestRule.setContent { SmartStepsTheme(darkTheme = false, content = content) }
    }

    private fun pressTab() {
        InstrumentationRegistry.getInstrumentation().sendKeyDownUpSync(KeyEvent.KEYCODE_TAB)
        composeTestRule.waitForIdle()
    }

    private fun hasColor(tag: String, color: Color) = countColor(tag, color) > 0

    private fun countColor(tag: String, color: Color): Int {
        val pixels = composeTestRule.onNodeWithTag(tag).captureToImage().toPixelMap()
        return (0 until pixels.height).sumOf { y -> (0 until pixels.width).count { x -> pixels[x, y] == color } }
    }
}
