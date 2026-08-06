plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.motosos.driver.ui.navigation"
    compileSdk { version = release(36) { minorApiLevel = 1 } }

    defaultConfig { minSdk = 24 }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures { compose = true }
}

dependencies {
    implementation(project(":core:permissions"))
    implementation(project(":service:monitoring"))
    implementation(project(":ui:driver"))
    implementation(project(":ui:emergency"))
    implementation(project(":ui:monitor"))
    implementation(project(":ui:permissions"))
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.navigation.compose)
}
