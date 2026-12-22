package kr.co.mky.smartsteps.convention

import assertk.all
import assertk.assertFailure
import assertk.assertThat
import assertk.assertions.contains
import assertk.assertions.hasMessage
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isInstanceOf
import assertk.assertions.isTrue
import org.gradle.api.GradleException
import org.gradle.api.Project
import org.gradle.testfixtures.ProjectBuilder
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.junit.jupiter.params.provider.ValueSource

class ModuleDependencyRuleTest {

    /** `design.md` 2번의 표. 규칙 구현을 참조하지 않고 그대로 옮겨 적는다. */
    private val allowed: Map<String, Set<String>> = buildMap {
        put(":core:domain", emptySet())
        put(":core:design-system", emptySet())
        put(":core:database", setOf(":core:domain"))
        put(":core:presentation", setOf(":core:domain"))
        put(":core:tracking", setOf(":core:domain"))
        put(":core:data", setOf(":core:domain", ":core:database"))
        listOf("profile", "home", "coach", "report").forEach { name ->
            put(":feature:$name:domain", setOf(":core:domain"))
            put(
                ":feature:$name:data",
                setOf(":feature:$name:domain", ":core:domain", ":core:data", ":core:database"),
            )
            put(
                ":feature:$name:presentation",
                setOf(":feature:$name:domain", ":core:domain", ":core:presentation", ":core:design-system"),
            )
        }
        put(":app", keys.toSet())
    }

    @Test
    fun `모든 모듈 쌍의 허용 여부가 표와 같다`() {
        val modules = allowed.keys
        val mismatches = modules.flatMap { from -> modules.map { to -> from to to } }
            .filter { (from, to) ->
                val expected = from == to || to in allowed.getValue(from)
                ModuleDependencyRule.isAllowed(from, to) != expected
            }

        assertThat(modules.size).isEqualTo(19)
        assertThat(mismatches).isEmpty()
    }

    @ParameterizedTest
    @CsvSource(
        // 화면과 데이터 계층의 분리
        ":feature:home:presentation, :feature:home:data",
        ":feature:home:data, :feature:home:presentation",
        ":feature:home:presentation, :core:database",
        ":feature:home:presentation, :core:data",
        // 기능 사이의 독립
        ":feature:report:presentation, :feature:home:domain",
        ":feature:report:data, :feature:home:data",
        ":feature:report:domain, :feature:home:domain",
        // 플랫폼에 독립적인 도메인
        ":feature:home:domain, :feature:home:data",
        ":feature:home:domain, :feature:home:presentation",
        ":core:domain, :core:data",
        // 앱 모듈의 조립
        ":core:data, :app",
        ":feature:home:presentation, :app",
    )
    fun `명세의 금지 시나리오를 허용하지 않는다`(from: String, to: String) {
        assertThat(ModuleDependencyRule.isAllowed(from, to)).isFalse()
    }

    @Test
    fun `표에 없는 모듈은 다른 모듈에 의존할 수 없다`() {
        assertThat(ModuleDependencyRule.isAllowed(":core:unknown", ":core:domain")).isFalse()
        assertThat(ModuleDependencyRule.isAllowed(":feature:home:unknown", ":core:domain")).isFalse()
        assertThat(ModuleDependencyRule.isAllowed(":core:unknown", ":core:unknown")).isTrue()
    }

    @ParameterizedTest
    @ValueSource(strings = ["implementation", "testImplementation", "androidTestImplementation"])
    fun `금지한 의존을 추가하면 두 모듈의 경로를 담아 실패한다`(configuration: String) {
        val from = projectAt(":feature:home:presentation")
        val to = from.rootProject.project(":feature:home:data")
        from.configurations.create(configuration)
        from.enforceModuleDependencyRule()

        assertFailure { from.dependencies.add(configuration, to) }.all {
            isInstanceOf<GradleException>()
            hasMessage(ModuleDependencyRule.violationMessage(from.path, to.path))
        }
        assertThat(ModuleDependencyRule.violationMessage(from.path, to.path)).all {
            contains(":feature:home:presentation")
            contains(":feature:home:data")
        }
    }

    @Test
    fun `허용한 의존과 외부 라이브러리는 추가된다`() {
        val from = projectAt(":feature:home:presentation")
        from.enforceModuleDependencyRule()
        val implementation = from.configurations.create("implementation")

        from.dependencies.add("implementation", from.rootProject.project(":feature:home:domain"))
        from.dependencies.add("implementation", from)
        from.dependencies.add("implementation", "com.example:library:1.0")

        assertThat(implementation.dependencies.size).isEqualTo(3)
    }

    private fun projectAt(path: String): Project {
        val root = ProjectBuilder.builder().build()
        val feature = root.child("feature").child("home")
        listOf("domain", "data", "presentation").forEach { feature.child(it) }
        return root.project(path)
    }

    private fun Project.child(name: String): Project =
        ProjectBuilder.builder().withName(name).withParent(this).build()
}
