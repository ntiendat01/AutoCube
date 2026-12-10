plugins { alias(libs.plugins.android.library); alias(libs.plugins.kotlin.android) }
android {
    namespace = "vn.autocube.vision"
    compileSdk = 36
    defaultConfig { minSdk = 26 }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
}
kotlin { jvmToolchain(17) }
dependencies {
    implementation(project(":core:cube"))
    implementation(libs.camera.camera2); implementation(libs.camera.lifecycle); implementation(libs.camera.view)
    testImplementation(libs.junit)
}
