plugins {
    alias(libs.plugins.pritom.android.application)
    alias(libs.plugins.pritom.android.compose)
}

android {
    namespace = "net.live.ent.shopcraftpremiume_commerce"

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
}

dependencies {
    implementation(project(":core:common"))
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.animation.graphics)
}