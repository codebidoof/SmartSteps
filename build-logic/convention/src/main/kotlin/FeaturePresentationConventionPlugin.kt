import kr.co.mky.smartsteps.convention.enforceModuleDependencyRule
import kr.co.mky.smartsteps.convention.library
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.dependencies

class FeaturePresentationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        enforceModuleDependencyRule()
        pluginManager.apply(AndroidLibraryConventionPlugin::class)
        pluginManager.apply(AndroidComposeConventionPlugin::class)

        dependencies {
            "implementation"(project("${parent!!.path}:domain"))
            "implementation"(project(":core:domain"))
            "implementation"(project(":core:presentation"))
            "implementation"(project(":core:design-system"))
            "implementation"(library("androidx-compose-material3"))
            "implementation"(library("androidx-lifecycle-runtime-compose"))
            "implementation"(library("androidx-lifecycle-viewmodel-ktx"))
            "implementation"(library("koin-androidx-compose"))
        }
    }
}
