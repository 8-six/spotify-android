plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.quackify.backend.library"
    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }

    defaultConfig {
        minSdk = 24
    }

    testOptions { unitTests.isReturnDefaultValues = true }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    testImplementation(libs.junit)
    testImplementation(libs.json.test)
    api(project(":krespot-api"))
    api(project(":krespot-model"))
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.okhttp)
}
