
plugins {
    id ("purplevision.android.library")
    id ("purplevision.android.library.compose")
}
android {
    namespace = "com.purplevision.color"
}
dependencies {
    api(libs.compose.ui)
    api(libs.core.ktx)
    api(libs.material3)
}