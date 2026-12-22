package kr.co.mky.smartsteps.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import kr.co.mky.smartsteps.core.designsystem.R

/** 숫자와 앱 이름에만 쓰는 글자 스타일. 글꼴에 한글이 없으므로 다른 글자는 `MaterialTheme.typography`로 표시한다. */
@Immutable
data class SmartStepsNumbers(
    val displayLg: TextStyle,
    val display: TextStyle,
    val displaySm: TextStyle,
    val metric: TextStyle,
    /** 앱 이름 "Smart Step" 전용 */
    val wordmark: TextStyle,
)

private val BarlowCondensed = FontFamily(
    Font(R.font.barlow_condensed_bold_italic, FontWeight.Bold, FontStyle.Italic),
    Font(R.font.barlow_condensed_extrabold_italic, FontWeight.ExtraBold, FontStyle.Italic),
)

/** 모든 숫자의 폭을 같게 하는 글꼴 기능. 값이 바뀌어도 글자가 좌우로 흔들리지 않는다. */
private const val TABULAR_FIGURES = "tnum"

internal val DefaultSmartStepsNumbers = SmartStepsNumbers(
    displayLg = numberFontStyle(size = 140, line = 124, weight = FontWeight.ExtraBold, tracking = -2.0),
    display = numberFontStyle(size = 106, line = 96, weight = FontWeight.ExtraBold, tracking = -3.0),
    displaySm = numberFontStyle(size = 60, line = 60, weight = FontWeight.ExtraBold, tracking = -1.4),
    metric = numberFontStyle(size = 32, line = 34, weight = FontWeight.Bold, tracking = -0.4),
    wordmark = numberFontStyle(size = 44, line = 60, weight = FontWeight.ExtraBold, tracking = -0.5),
)

/** 자간을 `em`으로 두어, 자동 크기 조절로 글자가 줄어도 비율이 유지된다. */
private fun numberFontStyle(size: Int, line: Int, weight: FontWeight, tracking: Double) = TextStyle(
    fontFamily = BarlowCondensed,
    fontStyle = FontStyle.Italic,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = line.sp,
    letterSpacing = (tracking / size).em,
    fontFeatureSettings = TABULAR_FIGURES,
    lineHeightStyle = CenteredLineHeight,
)
