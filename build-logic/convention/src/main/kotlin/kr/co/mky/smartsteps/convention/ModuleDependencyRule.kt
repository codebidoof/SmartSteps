package kr.co.mky.smartsteps.convention

import org.gradle.api.GradleException
import org.gradle.api.Project
import org.gradle.api.artifacts.ProjectDependency
import org.gradle.kotlin.dsl.withType

/** 모듈이 의존할 수 있는 프로젝트 모듈을 정한다. 여기에 없는 의존은 모두 금지한다. */
internal object ModuleDependencyRule {

    private const val APP = ":app"
    private const val CORE_DOMAIN = ":core:domain"
    private const val CORE_DATA = ":core:data"
    private const val CORE_DATABASE = ":core:database"
    private const val CORE_PRESENTATION = ":core:presentation"
    private const val CORE_DESIGN_SYSTEM = ":core:design-system"
    private const val CORE_TRACKING = ":core:tracking"

    private val FEATURE_PATH = Regex("(:feature:[^:]+):(domain|data|presentation)")

    fun isAllowed(from: String, to: String): Boolean =
        from == to || from == APP || to in allowedDependencies(from)

    fun violationMessage(from: String, to: String): String =
        "허용하지 않은 모듈 의존입니다: $from → $to. " +
            "허용 목록은 build-logic의 ModuleDependencyRule에 있습니다."

    private fun allowedDependencies(from: String): Set<String> = when (from) {
        CORE_DATABASE, CORE_PRESENTATION, CORE_TRACKING -> setOf(CORE_DOMAIN)
        CORE_DATA -> setOf(CORE_DOMAIN, CORE_DATABASE)
        else -> allowedFeatureDependencies(from)
    }

    private fun allowedFeatureDependencies(from: String): Set<String> {
        val (feature, layer) = FEATURE_PATH.matchEntire(from)?.destructured ?: return emptySet()
        return when (layer) {
            "domain" -> setOf(CORE_DOMAIN)
            "data" -> setOf("$feature:domain", CORE_DOMAIN, CORE_DATA, CORE_DATABASE)
            else -> setOf("$feature:domain", CORE_DOMAIN, CORE_PRESENTATION, CORE_DESIGN_SYSTEM)
        }
    }
}

/** 테스트 구성을 포함한 모든 구성에서, 프로젝트 의존이 추가되는 즉시 검사한다. */
internal fun Project.enforceModuleDependencyRule() {
    val from = path
    configurations.configureEach {
        dependencies.withType<ProjectDependency>().all {
            val to = path
            if (!ModuleDependencyRule.isAllowed(from, to)) {
                throw GradleException(ModuleDependencyRule.violationMessage(from, to))
            }
        }
    }
}
