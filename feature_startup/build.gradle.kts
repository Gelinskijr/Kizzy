plugins {
    id ("purplevision.android.library")
    id ("purplevision.android.library.compose")
    id ("purplevision.android.feature")
}

android {
    namespace = "com.my.purplevision.feature_startup"
}

dependencies {
    implementation (libs.activity.compose)
    implementation (libs.material.icons.extended)
    implementation (libs.accompanist.permission)
    implementation (libs.kotlinx.serialization.json)
}