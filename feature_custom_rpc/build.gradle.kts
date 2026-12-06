plugins {
    id ("purplevision.android.library")
    id ("purplevision.android.library.compose")
    id ("purplevision.android.feature")
    id ("purplevision.android.hilt")
}

android {
    namespace = "com.my.purplevision.feature_custom_rpc"
}

dependencies {
    implementation (libs.material.icons.extended)
    implementation(libs.accompanist.permission)
    implementation(libs.activity.compose)
    implementation(libs.blankj.utilcodex)
    implementation(libs.coil)
    implementation(libs.kotlinx.serialization.json)
    implementation(projects.featureRpcBase)
    implementation(projects.featureProfile)
}