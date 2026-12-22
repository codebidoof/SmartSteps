import androidx.room3.gradle.RoomExtension
import kr.co.mky.smartsteps.convention.enforceModuleDependencyRule
import kr.co.mky.smartsteps.convention.library
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies

/** `android.library`를 먼저 적용한 모듈에 쓴다. */
class RoomConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        enforceModuleDependencyRule()
        pluginManager.apply("com.google.devtools.ksp")
        pluginManager.apply("androidx.room3")

        extensions.configure<RoomExtension> {
            schemaDirectory(layout.projectDirectory.dir("schemas"))
        }

        dependencies {
            "implementation"(library("room-runtime"))
            "ksp"(library("room-compiler"))
        }
    }
}
