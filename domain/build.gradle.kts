import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// Pure Kotlin/JVM module: no Android plugin, so Android APIs cannot be used here.
// This is what enforces "the domain layer has no Android dependencies" at compile time.
plugins {
    alias(libs.plugins.kotlin.jvm)
}

java {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_11)
    }
}

dependencies {
    // api: Flow appears in the public repository interfaces, so consumers need it too.
    api(libs.kotlinx.coroutines.core)
    // Plain Java annotations (@Inject, @Singleton): lets Hilt create use cases without
    // the domain module depending on Hilt or Android.
    api(libs.javax.inject)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}
