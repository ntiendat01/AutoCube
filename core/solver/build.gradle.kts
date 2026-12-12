plugins { alias(libs.plugins.kotlin.jvm) }
kotlin { jvmToolchain(17) }
dependencies { testImplementation(libs.junit); implementation(project(":core:cube")); implementation(libs.coroutines) }
tasks.test {
    systemProperty("autocube.corpus", providers.gradleProperty("corpus").getOrElse("20"))
    systemProperty("autocube.tables", rootProject.file("app/src/main/assets/solver-tables-v1.acb").absolutePath)
}

tasks.register<JavaExec>("benchmark") {
    dependsOn(tasks.testClasses)
    classpath = sourceSets.test.get().runtimeClasspath
    mainClass.set("vn.autocube.solver.SolverBenchmark")
    args(providers.gradleProperty("corpus").getOrElse("1000"), rootProject.file("app/src/main/assets/solver-tables-v1.acb").absolutePath)
}

tasks.register<JavaExec>("generateTables") {
    dependsOn(tasks.testClasses)
    classpath = sourceSets.test.get().runtimeClasspath
    mainClass.set("vn.autocube.solver.TableGenerator")
    args(rootProject.file("app/src/main/assets/solver-tables-v1.acb").absolutePath)
}
