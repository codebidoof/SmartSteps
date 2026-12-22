package kr.co.mky.smartsteps.core.designsystem.component

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kr.co.mky.smartsteps.core.designsystem.theme.SmartStepsTheme
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin

enum class SmartStepsProgressBarSize(internal val height: Dp) {
    /** 리포트의 요일 카드 */
    Small(10.dp),

    /** 넓은 화면의 리포트 */
    Medium(16.dp),

    /** 홈의 목표 진행률 */
    Large(20.dp),
}

/** 시안의 `repeating-linear-gradient(102deg, …)`. 조각과 틈의 너비는 기울기에 수직인 방향으로 잰다. */
private val StripeWidth = 11.dp
private val StripeGap = 4.dp
private val StripeAngle = Math.toRadians(102.0)

/**
 * @param progress 1은 100%다. 1을 넘으면 막대는 가득 차고, 스크린 리더는 실제 비율을 읽는다.
 * @param contentDescription 무엇의 진행률인지. 예: "목표 진행률"
 */
@Composable
fun SmartStepsProgressBar(
    progress: Float,
    contentDescription: String,
    modifier: Modifier = Modifier,
    size: SmartStepsProgressBarSize = SmartStepsProgressBarSize.Large,
    paused: Boolean = false,
) {
    val trackColor = SmartStepsTheme.colors.progressTrack
    val fillColor = if (paused) MaterialTheme.colorScheme.outline else SmartStepsTheme.colors.progress
    val fraction = filledFraction(progress)

    Spacer(
        modifier = modifier
            .fillMaxWidth()
            .height(size.height)
            .semantics {
                this.contentDescription = contentDescription
                progressBarRangeInfo = ProgressBarRangeInfo(fraction, 0f..1f)
                stateDescription = percentText(progress)
            }
            .drawWithCache {
                val stripes = stripesPath(this.size)
                onDrawBehind {
                    // 기울어진 첫 조각과 마지막 조각은 막대 밖으로 나가므로 함께 자른다.
                    clipRect {
                        clipPath(stripes) {
                            drawRect(trackColor)
                            drawRect(fillColor, size = Size(this.size.width * fraction, this.size.height))
                        }
                    }
                }
            },
    )
}

/** 막대에서 채울 비율. 기록이 없어 비율을 구할 수 없으면(NaN) 비워 둔다. */
internal fun filledFraction(progress: Float): Float = if (progress.isNaN()) 0f else progress.coerceIn(0f, 1f)

/** 목표에 닿기 전에 100%로 읽지 않도록 소수점 아래를 버린다. 작은 값을 더해 1.18이 117%가 되는 오차를 막는다. */
internal fun percentText(progress: Float): String {
    val percent = if (progress.isNaN()) 0 else floor(progress * 100.0 + 0.001).toInt()
    return "${percent.coerceAtLeast(0)}%"
}

private fun Density.stripesPath(size: Size): Path {
    val period = ((StripeWidth + StripeGap).toPx() / sin(StripeAngle)).toFloat()
    val width = (StripeWidth.toPx() / sin(StripeAngle)).toFloat()
    // 아래쪽이 왼쪽으로 밀려 숫자의 기울기와 같은 방향이 된다.
    val bottomShift = (size.height * cos(StripeAngle) / sin(StripeAngle)).toFloat()
    return Path().apply {
        var left = 0f
        while (left + bottomShift < size.width) {
            moveTo(left, 0f)
            lineTo(left + width, 0f)
            lineTo(left + width + bottomShift, size.height)
            lineTo(left + bottomShift, size.height)
            close()
            left += period
        }
    }
}

@ComponentPreviews
@Composable
private fun ProgressBarPreview() {
    PreviewColumn {
        SmartStepsProgressBar(0f, contentDescription = "목표 진행률")
        SmartStepsProgressBar(0.78f, contentDescription = "목표 진행률")
        SmartStepsProgressBar(1.18f, contentDescription = "목표 진행률")
        SmartStepsProgressBar(0.78f, contentDescription = "목표 진행률", paused = true)
        SmartStepsProgressBar(0.78f, contentDescription = "목표 진행률", size = SmartStepsProgressBarSize.Medium)
        SmartStepsProgressBar(0.78f, contentDescription = "목표 진행률", size = SmartStepsProgressBarSize.Small)
    }
}
