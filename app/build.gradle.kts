plugins { alias(libs.plugins.android.application); alias(libs.plugins.kotlin.android); alias(libs.plugins.kotlin.compose) }
android {
    namespace = "vn.autocube"
    compileSdk = 36
    defaultConfig { applicationId = "vn.autocube"; minSdk = 26; targetSdk = 36; versionCode = 1; versionName = "0.1.0"; testInstrumentationRunner = providers.gradleProperty("instrumentationRunner").getOrElse("vn.autocube.SolverSmokeInstrumentation") }
    buildFeatures { compose = true }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
}
kotlin { jvmToolchain(17) }
dependencies {
    implementation(project(":core:cube")); implementation(project(":core:solver")); implementation(project(":core:data")); implementation(project(":core:vision"))
    implementation(libs.camera.view); implementation(libs.camera.lifecycle)
    implementation(platform(libs.compose.bom)); implementation(libs.compose.ui); implementation(libs.compose.material)
    implementation(libs.activity.compose); implementation(libs.lifecycle.compose); implementation(libs.lifecycle.viewmodel)
    implementation(libs.compose.preview); debugImplementation(libs.compose.tooling)
    testImplementation(libs.junit)
}
