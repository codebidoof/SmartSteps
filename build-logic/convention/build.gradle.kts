import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    `kotlin-dsl`
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_17
    }
}

dependencies {
    compileOnly(libs.android.gradle.plugin)
    compileOnly(libs.kotlin.gradle.plugin)
    compileOnly(libs.room.gradle.plugin)

    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.assertk)
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.platform.launcher)
}

tasks.test {
    useJUnitPlatform()
}

gradlePlugin {
    plugins {
        register("androidApplication") {
            id = "kr.co.mky.smartsteps.android.application"
            implementationClass = "AndroidApplicationConventionPlugin"
        }
        register("androidLibrary") {
            id = "kr.co.mky.smartsteps.android.library"
            implementationClass = "AndroidLibraryConventionPlugin"
        }
        register("androidCompose") {
            id = "kr.co.mky.smartsteps.android.compose"
            implementationClass = "AndroidComposeConventionPlugin"
        }
        register("jvmLibrary") {
            id = "kr.co.mky.smartsteps.jvm.library"
            implementationClass = "JvmLibraryConventionPlugin"
        }
        register("room") {
            id = "kr.co.mky.smartsteps.room"
            implementationClass = "RoomConventionPlugin"
        }
        register("featureDomain") {
            id = "kr.co.mky.smartsteps.feature.domain"
            implementationClass = "FeatureDomainConventionPlugin"
        }
        register("featureData") {
            id = "kr.co.mky.smartsteps.feature.data"
            implementationClass = "FeatureDataConventionPlugin"
        }
        register("featurePresentation") {
            id = "kr.co.mky.smartsteps.feature.presentation"
            implementationClass = "FeaturePresentationConventionPlugin"
        }
    }
}
