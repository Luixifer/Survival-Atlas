plugins {
    alias(libs.plugins.android)
    alias(libs.plugins.kotlin)
    alias(libs.plugins.compose)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.lusanstudios.survivalatlas"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.lusanstudios.survivalatlas"
        minSdk = 26
        targetSdk = 35
        versionCode = 5
        versionName = "0.1.4"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    buildFeatures { compose = true; buildConfig = true }
    sourceSets {
        getByName("main").assets.srcDir(rootProject.file("content/approved"))
        getByName("debug").assets.srcDir(rootProject.file("content/draft"))
    }
}

kotlin { jvmToolchain(21) }
ksp { arg("room.schemaLocation", "$projectDir/schemas") }

val validateContent by tasks.registering(Exec::class) {
    workingDir = rootProject.projectDir
    commandLine("python3", "tools/validate_content.py")
}
tasks.named("preBuild") { dependsOn(validateContent) }

dependencies {
    implementation(platform(libs.compose.bom))
    implementation(libs.material3)
    implementation(libs.activity)
    implementation(libs.navigation)
    implementation(libs.viewmodel)
    implementation(libs.runtime)
    implementation(libs.room.runtime)
    implementation(libs.datastore)
    ksp(libs.room.compiler)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.compose.bom))
    androidTestImplementation(libs.android.junit)
    androidTestImplementation(libs.compose.test)
}
