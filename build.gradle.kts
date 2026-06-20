plugins {
    // Force this line to be exactly 8.7.3
    id("com.android.application") version "8.7.3" apply false
    id("com.android.library") version "8.7.3" apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
}