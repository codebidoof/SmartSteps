import com.android.build.api.dsl.LibraryExtension
import kr.co.mky.smartsteps.convention.configureCompose
import kr.co.mky.smartsteps.convention.enforceModuleDependencyRule
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

/** `android.library`를 먼저 적용한 모듈에 쓴다. */
class AndroidComposeConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        enforceModuleDependencyRule()
        extensions.configure<LibraryExtension> {
            configureCompose(this)
        }
    }
}
