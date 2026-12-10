plugins { alias(libs.plugins.kotlin.jvm) }
kotlin { jvmToolchain(17) }
dependencies { testImplementation(libs.junit); implementation(project(":core:cube")); implementation(libs.coroutines) }
tasks.test { systemProperty("autocube.corpus", providers.gradleProperty("corpus").getOrElse("20")) }
