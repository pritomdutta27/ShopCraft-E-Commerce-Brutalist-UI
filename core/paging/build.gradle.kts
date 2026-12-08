plugins {
    alias(libs.plugins.pritom.android.network)
}

android {
    namespace = "dev.pritom.paging"
}

dependencies {
    implementation(libs.androidx.paging.runtime)

    testImplementation(kotlin("test"))
    testImplementation(libs.androidx.paging.common)
    testImplementation(libs.kotlinx.coroutines.test)
}
