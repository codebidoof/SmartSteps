package kr.co.mky.smartsteps.convention

import org.gradle.api.GradleException
import org.gradle.api.Project
import org.gradle.api.artifacts.ProjectDependency
import org.gradle.kotlin.dsl.withType

/**
 * 모듈마다 의존할 수 있는 프로젝트 모듈을 정한 허용 목록이다.
 *
 * 한 기능의 변경이 다른 기능이나 계층으로 번지지 않게 하는 규칙이며, 여기에 없는 의존은 모두 금지한다.
 * 모듈 경로는 모두 `:core:domain` 같은 Gradle 경로로 다룬다.
 * 외부 라이브러리는 검사하지 않는다. 빌드에서 실제로 검사하는 곳은 [enforceModuleDependencyRule]이다.
 */
internal object ModuleDependencyRule {

    private const val APP = ":app"
    private const val CORE_DOMAIN = ":core:domain"
    private const val CORE_DATA = ":core:data"
    private const val CORE_DATABASE = ":core:database"
    private const val CORE_PRESENTATION = ":core:presentation"
    private const val CORE_DESIGN_SYSTEM = ":core:design-system"
    private const val CORE_TRACKING = ":core:tracking"

    // 그룹 1은 기능 경로(`:feature:home`), 그룹 2는 계층(`domain`)
    private val FEATURE_PATH = Regex("(:feature:[^:]+):(domain|data|presentation)")

    /**
     * [from] 모듈이 [to] 모듈에 의존해도 되는지 확인한다.
     *
     * 자기 자신에 대한 의존은 항상 허용하고, 모든 모듈을 연결하는 `:app`은 어떤 모듈에든 의존할 수 있다.
     *
     * @param from 의존을 추가하는 모듈의 경로
     * @param to 의존 대상 모듈의 경로
     * @return 허용하면 `true`. 목록에 없는 모듈은 자기 자신 외에는 항상 `false`
     */
    fun isAllowed(from: String, to: String): Boolean =
        from == to || from == APP || to in allowedDependencies(from)

    /**
     * 금지한 의존이 추가됐을 때 보여 줄 빌드 오류 문구를 만든다.
     *
     * @param from 의존을 추가한 모듈의 경로
     * @param to 의존 대상 모듈의 경로
     * @return 두 모듈의 경로와 허용 목록의 위치를 담은 문구
     */
    fun violationMessage(from: String, to: String): String =
        "허용하지 않은 모듈 의존입니다: $from → $to. " +
            "허용 목록은 build-logic의 ModuleDependencyRule에 있습니다."

    /** [from]이 의존할 수 있는 모듈의 경로를 돌려준다. `:app`과 자기 자신은 [isAllowed]가 먼저 처리한다. */
    private fun allowedDependencies(from: String): Set<String> = when (from) {
        CORE_DATABASE, CORE_PRESENTATION, CORE_TRACKING -> setOf(CORE_DOMAIN)
        CORE_DATA -> setOf(CORE_DOMAIN, CORE_DATABASE)
        // 기능 모듈과, 아무 모듈에도 의존할 수 없는 :core:domain·:core:design-system
        else -> allowedFeatureDependencies(from)
    }

    /**
     * 기능 모듈이 의존할 수 있는 모듈의 경로를 돌려준다.
     *
     * 기능 모듈 중에서는 같은 기능의 `domain`만 허용한다. 그래서 다른 기능에 의존할 수 없고,
     * `data`와 `presentation`도 서로 의존할 수 없다.
     */
    private fun allowedFeatureDependencies(from: String): Set<String> {
        // 기능 모듈이 아니거나 정해 둔 세 계층이 아니면 아무 의존도 허용하지 않음
        val (feature, layer) = FEATURE_PATH.matchEntire(from)?.destructured ?: return emptySet()

        return when (layer) {
            "domain" -> setOf(CORE_DOMAIN)
            "data" -> setOf("$feature:domain", CORE_DOMAIN, CORE_DATA, CORE_DATABASE)
            // FEATURE_PATH가 계층을 셋으로 제한하므로 남는 것은 presentation뿐임
            else -> setOf("$feature:domain", CORE_DOMAIN, CORE_PRESENTATION, CORE_DESIGN_SYSTEM)
        }
    }
}

/**
 * 이 프로젝트에 추가되는 모듈 의존을 [ModuleDependencyRule]로 검사한다.
 *
 * 모든 컨벤션 플러그인이 호출하므로, 플러그인을 적용한 모듈은 따로 설정하지 않아도 검사를 받는다.
 * `testImplementation` 같은 테스트 구성에도 똑같이 적용한다.
 *
 * @receiver 검사할 모듈의 프로젝트
 * @throws GradleException 허용하지 않은 의존이 추가되면, 그 즉시 빌드 구성을 실패시킴
 */
internal fun Project.enforceModuleDependencyRule() {
    // 아래 all 블록 안의 path는 의존 대상의 경로를 가리키므로 이 모듈의 경로를 미리 저장
    val from = path

    // configureEach와 all은 이미 있는 항목뿐 아니라 이후에 추가되는 구성과 의존에도 적용됨
    configurations.configureEach {
        dependencies.withType<ProjectDependency>().all {
            val to = path
            if (!ModuleDependencyRule.isAllowed(from, to)) {
                throw GradleException(ModuleDependencyRule.violationMessage(from, to))
            }
        }
    }
}
