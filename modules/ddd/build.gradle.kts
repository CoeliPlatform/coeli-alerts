plugins {
    alias(libs.plugins.conventions.kotlin.jvm)
    alias(libs.plugins.ksp)
}

dependencies {
    api(libs.arrow.core)
    implementation(libs.arrow.optics)
    implementation(libs.arrow.fx.coroutines)
    ksp(libs.arrow.optics.ksp.plugin)

    testImplementation(libs.kotlinx.coroutines.test)
}
