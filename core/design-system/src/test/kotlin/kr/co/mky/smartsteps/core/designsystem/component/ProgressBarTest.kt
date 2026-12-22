package kr.co.mky.smartsteps.core.designsystem.component

import assertk.assertThat
import assertk.assertions.isEqualTo
import org.junit.jupiter.api.Test

class ProgressBarTest {

    @Test
    fun `범위 안의 비율은 그대로 채운다`() {
        assertThat(filledFraction(0f)).isEqualTo(0f)
        assertThat(filledFraction(0.78f)).isEqualTo(0.78f)
        assertThat(filledFraction(1f)).isEqualTo(1f)
    }

    @Test
    fun `범위를 벗어난 비율은 빈 막대와 가득 찬 막대로 제한한다`() {
        assertThat(filledFraction(-0.2f)).isEqualTo(0f)
        assertThat(filledFraction(1.18f)).isEqualTo(1f)
        assertThat(filledFraction(Float.POSITIVE_INFINITY)).isEqualTo(1f)
    }

    @Test
    fun `비율을 구할 수 없으면 비워 두고 0퍼센트로 읽는다`() {
        assertThat(filledFraction(Float.NaN)).isEqualTo(0f)
        assertThat(percentText(Float.NaN)).isEqualTo("0%")
    }

    @Test
    fun `100퍼센트를 넘어도 실제 비율을 읽는다`() {
        assertThat(percentText(1.18f)).isEqualTo("118%")
        assertThat(percentText(7.05f)).isEqualTo("705%")
    }

    @Test
    fun `목표에 닿기 전에는 100퍼센트로 읽지 않는다`() {
        assertThat(percentText(5_999 / 6_000f)).isEqualTo("99%")
        assertThat(percentText(4_712 / 6_000f)).isEqualTo("78%")
    }

    @Test
    fun `모든 정수 퍼센트를 소수 오차 없이 읽는다`() {
        (0..200).forEach { percent ->
            assertThat(percentText(percent / 100f)).isEqualTo("$percent%")
        }
    }

    @Test
    fun `음수 비율은 0퍼센트로 읽는다`() {
        assertThat(percentText(-0.5f)).isEqualTo("0%")
    }
}
