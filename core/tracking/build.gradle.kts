plugins {
    alias(libs.plugins.convention.android.library)
}

dependencies {
    implementation(project(":core:domain"))
}
