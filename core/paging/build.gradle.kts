plugins {
    alias(libs.plugins.pritom.android.network)
}

android {
    namespace = "dev.pritom.paging"
}

dependencies {
    implementation(libs.androidx.paging.runtime)
    testImplementation(libs.androidx.paging.common)
}