plugins {
    alias(libs.plugins.oshikatsu.library)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "jp.shilokuma.oshicon.navigation"
}

dependencies {
    api(libs.androidx.navigation3.runtime)
    implementation(libs.kotlinx.serialization.core)
}
