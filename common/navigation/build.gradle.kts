plugins {
    id ("purplevision.android.library")
    id ("purplevision.android.library.compose")
}

android {
    namespace = "com.my.purplevision.navigation"
}

dependencies {
    implementation (libs.compose.ui)
    implementation (libs.compose.navigation)
    implementation (libs.accompanist.navigation.animation)
}