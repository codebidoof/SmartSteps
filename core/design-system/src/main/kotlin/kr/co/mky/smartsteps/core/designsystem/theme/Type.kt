package kr.co.mky.smartsteps.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import kr.co.mky.smartsteps.core.designsystem.R

private val IbmPlexSansKr = FontFamily(
    Font(R.font.ibm_plex_sans_kr_regular, FontWeight.Normal),
    Font(R.font.ibm_plex_sans_kr_medium, FontWeight.Medium),
    Font(R.font.ibm_plex_sans_kr_semibold, FontWeight.SemiBold),
    Font(R.font.ibm_plex_sans_kr_bold, FontWeight.Bold),
)

private val HeadlineLg = bodyFontStyle(size = 30, line = 40, weight = FontWeight.Bold, tracking = -0.4)
private val Headline = bodyFontStyle(size = 24, line = 32, weight = FontWeight.Bold, tracking = -0.4)
private val Title = bodyFontStyle(size = 18, line = 26, weight = FontWeight.Bold, tracking = -0.2)
private val TitleSm = bodyFontStyle(size = 16, line = 24, weight = FontWeight.Bold, tracking = -0.2)
private val Body = bodyFontStyle(size = 16, line = 25, weight = FontWeight.Normal, tracking = -0.1)
private val BodySm = bodyFontStyle(size = 14, line = 21, weight = FontWeight.Normal, tracking = -0.1)
private val Label = bodyFontStyle(size = 14, line = 20, weight = FontWeight.SemiBold, tracking = 0.0)
private val Caption = bodyFontStyle(size = 12, line = 17, weight = FontWeight.Medium, tracking = 0.0)

/** 이름 옆 주석은 `docs/design/tokens.json`의 토큰이다. 주석이 없는 칸은 가까운 토큰으로 채웠다. */
internal val SmartStepsTypography = Typography(
    displayLarge = HeadlineLg,
    displayMedium = HeadlineLg,
    displaySmall = HeadlineLg,
    headlineLarge = HeadlineLg,
    headlineMedium = HeadlineLg, // headline-lg
    headlineSmall = Headline, // headline
    titleLarge = Title, // title
    titleMedium = TitleSm, // title-sm
    titleSmall = Label,
    bodyLarge = Body, // body
    bodyMedium = BodySm, // body-sm
    bodySmall = Caption, // caption
    labelLarge = Label, // label
    labelMedium = Caption,
    labelSmall = Caption,
)

private fun bodyFontStyle(size: Int, line: Int, weight: FontWeight, tracking: Double) = TextStyle(
    fontFamily = IbmPlexSansKr,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = line.sp,
    letterSpacing = (tracking / size).em,
    lineHeightStyle = CenteredLineHeight,
)

/** 글자를 줄 높이의 가운데에 두어 시안(CSS)과 위치를 맞춘다. */
internal val CenteredLineHeight = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None,
)
