package kr.co.mky.smartsteps.convention

import assertk.assertThat
import assertk.assertions.isEqualTo
import org.junit.jupiter.api.Test

class NamespaceTest {

    @Test
    fun `모듈 경로에서 namespace를 만든다`() {
        assertThat(namespaceOf(":core:design-system")).isEqualTo("kr.co.mky.smartsteps.core.designsystem")
        assertThat(namespaceOf(":feature:home:data")).isEqualTo("kr.co.mky.smartsteps.feature.home.data")
    }
}
