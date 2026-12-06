// Fake backend that stands in for the remote server.
// It sits outside the Clean Architecture layers: it must not depend on :domain or :data.
// The only contract between it and the app is the JSON it returns.
plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.flatrock.famousquotequiz.mockserver"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        minSdk = 26
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    // api: MockServerInterceptor is an okhttp3.Interceptor, so the app needs OkHttp to plug it in.
    api(libs.okhttp)
    implementation(libs.kotlinx.serialization.json)

    testImplementation(libs.junit)
}
