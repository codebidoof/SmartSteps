package kr.co.mky.smartsteps.convention

import org.gradle.api.Project
import org.gradle.api.tasks.testing.Test
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.withType

internal fun Project.configureUnitTest() {
    tasks.withType<Test>().configureEach {
        useJUnitPlatform()
    }

    dependencies {
        "testImplementation"(platform(library("junit-bom")))
        "testImplementation"(libs.findBundle("unit-test").get())
        "testRuntimeOnly"(library("junit-platform-launcher"))
    }
}
