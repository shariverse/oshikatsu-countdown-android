plugins {
    alias(libs.plugins.oshikatsu.feature)
}

android {
    namespace = "jp.shilokuma.oshicon.feature.widget"
}

dependencies {
    implementation(libs.androidx.glance.appwidget)
    implementation(libs.androidx.activity.compose)
}
