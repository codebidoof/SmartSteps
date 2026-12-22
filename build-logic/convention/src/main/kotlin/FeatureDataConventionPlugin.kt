import kr.co.mky.smartsteps.convention.enforceModuleDependencyRule
import kr.co.mky.smartsteps.convention.library
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.dependencies

class FeatureDataConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        enforceModuleDependencyRule()
        pluginManager.apply(AndroidLibraryConventionPlugin::class)

        dependencies {
            "implementation"(project("${parent!!.path}:domain"))
            "implementation"(project(":core:domain"))
            "implementation"(project(":core:data"))
            "implementation"(project(":core:database"))
            "implementation"(library("koin-android"))
        }
    }
}
