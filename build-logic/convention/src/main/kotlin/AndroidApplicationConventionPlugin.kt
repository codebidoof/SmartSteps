import com.android.build.api.dsl.ApplicationExtension
import kr.co.mky.smartsteps.convention.TARGET_SDK
import kr.co.mky.smartsteps.convention.configureAndroid
import kr.co.mky.smartsteps.convention.configureCompose
import kr.co.mky.smartsteps.convention.enforceModuleDependencyRule
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

class AndroidApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        enforceModuleDependencyRule()
        pluginManager.apply("com.android.application")

        extensions.configure<ApplicationExtension> {
            configureAndroid()
            defaultConfig.targetSdk = TARGET_SDK
            configureCompose(this)
        }
    }
}
