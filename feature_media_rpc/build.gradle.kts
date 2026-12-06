plugins {
    id ("purplevision.android.library")
    id ("purplevision.android.library.compose")
    id ("purplevision.android.feature")
}

android {
    namespace = "com.my.purplevision.feature_media_rpc"
}

dependencies {
    implementation(projects.featureRpcBase)
    implementation(libs.material.icons.extended)
}