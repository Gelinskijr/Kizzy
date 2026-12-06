plugins {
    id ("purplevision.android.library")
    id ("purplevision.android.feature")
    id ("purplevision.android.hilt")
}

android {
    namespace = "com.my.purplevision.feature_rpc_base"
}

dependencies {
    implementation (libs.blankj.utilcodex)
    implementation(libs.androidx.material)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.coil)
}