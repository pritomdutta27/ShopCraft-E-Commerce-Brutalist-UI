plugins {
    alias(libs.plugins.pritom.android.library)
    alias(libs.plugins.pritom.android.compose)
}

android {
    namespace = "site.pritom.designsystems"
}

dependencies {
    implementation(project(":core:common"))
    implementation(libs.androidx.compose.animation.graphics)
    implementation(libs.androidx.material.icons.core)
    implementation(libs.androidx.material.icons.extended)
    implementation(libs.androidx.palette.ktx)
    implementation(libs.androidx.compose.animation)

    implementation(libs.coil)
    implementation(libs.coil.compose)
}