plugins {
    alias(libs.plugins.oshikatsu.feature)
}

android {
    namespace = "jp.shilokuma.oshicon.feature.reminder"
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.datastore.preferences)
}
