package kr.co.mky.smartsteps.core.designsystem.theme

import androidx.compose.ui.graphics.Color
import assertk.assertThat
import assertk.assertions.hasSize
import assertk.assertions.isEmpty
import org.junit.jupiter.api.Test

class ColorSchemeTest {

    private val palette = colorsOf(Palette).values.toSet()

    @Test
    fun `라이트의 모든 Material 역할이 디자인 원색이다`() {
        assertThat(colorsOf(LightColorScheme).filterValues { it !in palette }).isEmpty()
    }

    @Test
    fun `다크의 모든 Material 역할이 디자인 원색이다`() {
        assertThat(colorsOf(DarkColorScheme).filterValues { it !in palette }).isEmpty()
    }

    /** 실패하면 Material 버전이 바뀌어 역할이 늘거나 줄어든 것이다. `Color.kt`에 새 역할을 지정한다. */
    @Test
    fun `Material 역할은 48개다`() {
        assertThat(colorsOf(LightColorScheme)).hasSize(48)
    }

    /** `Color`는 JVM에서 Long을 돌려주는 getter로 컴파일된다. */
    private fun colorsOf(source: Any): Map<String, Color> =
        source.javaClass.methods
            .filter { it.name.startsWith("get") && it.returnType == Long::class.javaPrimitiveType }
            .filter { it.parameterCount == 0 }
            .associate { it.name to Color((it.invoke(source) as Long).toULong()) }
}
