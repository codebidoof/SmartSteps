plugins {
    alias(libs.plugins.convention.android.library)
    alias(libs.plugins.convention.room)
}

dependencies {
    implementation(project(":core:domain"))
}

android {
    // 단위 테스트에서 android.database 예외를 직접 만들 수 있게 한다.
    testOptions.unitTests.isReturnDefaultValues = true
}
