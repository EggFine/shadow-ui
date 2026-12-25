plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.plugin.compose")
}

group = "com.eggfine.shadow"
version = "0.3.0"

android {
    namespace = "com.eggfine.shadow.ui"
    defaultConfig { minSdk = 33 }
    compileSdk {
        version = release(37) { minorApiLevel = 2 }
    }
    buildFeatures { compose = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    api(platform("androidx.compose:compose-bom:2026.11.01"))
    api("androidx.compose.ui:ui")
    api("androidx.compose.foundation:foundation")
    implementation("androidx.compose.animation:animation")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.11.1")
    implementation("androidx.core:core-ktx:1.19.1")
    constraints {
        implementation("androidx.activity:activity-ktx:1.13.0")
        implementation("androidx.annotation:annotation:1.10.0")
        implementation("androidx.tracing:tracing:1.2.0")
        implementation("androidx.navigationevent:navigationevent:1.2.0")
    }
    testImplementation("junit:junit:4.13.2")
}
