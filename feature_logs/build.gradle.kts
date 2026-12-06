plugins {
    id ("purplevision.android.library")
    id ("purplevision.android.library.compose")
    id ("purplevision.android.feature")
    id ("purplevision.android.hilt")
}

android {
    namespace = "com.my.purplevision.feature_logs"
}

dependencies {
    implementation (projects.theme)
    implementation(libs.activity.compose)
}