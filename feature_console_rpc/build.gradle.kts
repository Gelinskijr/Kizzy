plugins {
    id ("purplevision.android.library")
    id ("purplevision.android.library.compose")
    id ("purplevision.android.feature")
    id ("purplevision.android.hilt")
}

android {
    namespace = "com.my.purplevision.feature_console_rpc"
}

dependencies {
    implementation(projects.featureCustomRpc)
    implementation (projects.featureRpcBase)
    implementation (libs.material.icons.extended)
    implementation (libs.coil)
    implementation (libs.activity.compose)
    implementation (libs.kotlinx.serialization.json)
}