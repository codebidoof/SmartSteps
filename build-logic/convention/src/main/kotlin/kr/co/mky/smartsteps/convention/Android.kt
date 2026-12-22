package kr.co.mky.smartsteps.convention

import com.android.build.api.dsl.CommonExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

internal const val TARGET_SDK = 37

private const val BASE_NAMESPACE = "kr.co.mky.smartsteps"
private const val COMPILE_SDK = 37
private const val MIN_SDK = 26

/** Kotlin의 JVM 타깃은 AGP 내장 Kotlin이 `targetCompatibility`에 맞춘다. */
internal fun CommonExtension.configureAndroid() {
    compileSdk = COMPILE_SDK
    defaultConfig.apply {
        minSdk = MIN_SDK
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    compileOptions.apply {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

internal fun Project.configureCompose(android: CommonExtension) {
    pluginManager.apply("org.jetbrains.kotlin.plugin.compose")
    android.buildFeatures.compose = true

    dependencies {
        val bom = platform(library("androidx-compose-bom"))
        "implementation"(bom)
        "androidTestImplementation"(bom)
        "implementation"(library("androidx-compose-ui"))
        "implementation"(library("androidx-compose-ui-tooling-preview"))
        "debugImplementation"(library("androidx-compose-ui-tooling"))
    }
}

/** 예: `:core:design-system` → `kr.co.mky.smartsteps.core.designsystem` */
internal fun namespaceOf(modulePath: String): String =
    BASE_NAMESPACE + modulePath.replace("-", "").replace(":", ".")
