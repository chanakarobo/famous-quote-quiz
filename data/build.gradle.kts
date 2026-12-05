// Data layer: network, database, preferences and repository implementations.
// Depends on :domain (implements its interfaces); knows nothing about the UI.
plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.flatrock.famousquotequiz.data"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        minSdk = 26
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(project(":domain"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.kotlinx.coroutines.android)

    testImplementation(libs.junit)
}
