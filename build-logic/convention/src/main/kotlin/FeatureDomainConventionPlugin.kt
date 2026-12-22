import kr.co.mky.smartsteps.convention.enforceModuleDependencyRule
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.dependencies

class FeatureDomainConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        enforceModuleDependencyRule()
        pluginManager.apply(JvmLibraryConventionPlugin::class)

        dependencies {
            "implementation"(project(":core:domain"))
        }
    }
}
