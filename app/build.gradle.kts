plugins {
    alias(libs.plugins.convention.android.application)
}

android {
    namespace = "kr.co.mky.smartsteps"

    defaultConfig {
        applicationId = "kr.co.mky.smartsteps"
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
}

dependencies {
    implementation(project(":core:data"))
    implementation(project(":core:database"))
    implementation(project(":core:design-system"))
    implementation(project(":core:domain"))
    implementation(project(":core:presentation"))
    implementation(project(":core:tracking"))
    implementation(project(":feature:profile:domain"))
    implementation(project(":feature:profile:data"))
    implementation(project(":feature:profile:presentation"))
    implementation(project(":feature:home:domain"))
    implementation(project(":feature:home:data"))
    implementation(project(":feature:home:presentation"))
    implementation(project(":feature:coach:domain"))
    implementation(project(":feature:coach:data"))
    implementation(project(":feature:coach:presentation"))
    implementation(project(":feature:report:domain"))
    implementation(project(":feature:report:data"))
    implementation(project(":feature:report:presentation"))

    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.core.ktx)
    implementation(libs.koin.android)
}
