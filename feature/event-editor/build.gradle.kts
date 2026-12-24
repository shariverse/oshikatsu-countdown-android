plugins {
    alias(libs.plugins.oshikatsu.feature)
}

android {
    namespace = "jp.shilokuma.oshicon.feature.eventeditor"
}

dependencies {
    // 保存中に戻る操作を止める BackHandler のため
    implementation(libs.androidx.activity.compose)
}
