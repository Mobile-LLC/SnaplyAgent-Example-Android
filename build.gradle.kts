// AGP 8.7 + Kotlin 2.0, paired with the Gradle 8.13 wrapper — the same known-good combination the
// SDK itself builds against. If you bump one, check the compatibility matrix and bump all three.
plugins {
    id("com.android.application") version "8.7.3" apply false
    id("org.jetbrains.kotlin.android") version "2.0.21" apply false
    // Only for the one Compose screen (ComposeActivity). An app without Compose leaves it out.
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.21" apply false
}
