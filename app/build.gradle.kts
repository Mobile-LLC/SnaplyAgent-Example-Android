plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.example.snaplyexample"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.snaplyexample"
        // The SDK's own floor. Raising yours is fine; going below 24 is not.
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    // The whole integration. Resolved from Maven Central with no credentials — nothing else to add,
    // and no transitive setup for the host app to do.
    implementation("com.snaplyagent:agent:2.52.0")

    // Optional add-ons. Always the SAME version as the core artifact above.
    // Whole-screen live view: adding it is the whole integration — it installs itself on app start.
    implementation("com.snaplyagent:agent-whole-screen:2.52.0")
    // Per-composable redaction (Modifier.snaplyRedact()) for screens drawn with Jetpack Compose:
    // ComposeActivity. An app with no Compose leaves this and the four lines below out.
    implementation("com.snaplyagent:agent-compose:2.52.0")
    implementation(platform("androidx.compose:compose-bom:2024.10.01"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.activity:activity-compose:1.9.3")
}
