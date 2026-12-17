plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    jacoco
}

android {
    namespace = "com.foodrec.assistant"
    compileSdk {
        version = release(37) { minorApiLevel = 1 } // newest libs need 37.1; targetSdk stays 36
    }

    defaultConfig {
        applicationId = "com.foodrec.assistant"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures { compose = true }

    testOptions {
        unitTests.isIncludeAndroidResources = true
    }

    lint {
        abortOnError = true
        checkDependencies = true
        xmlReport = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.compose.material3)
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)
    implementation(libs.datastore.preferences)
    implementation(libs.kotlinx.coroutines.android)

    debugImplementation(libs.compose.ui.tooling)
    debugImplementation(libs.compose.ui.test.manifest)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.androidx.test.junit)
    testImplementation(platform(libs.compose.bom))
    testImplementation(libs.compose.ui.test.junit4)
    testImplementation(libs.room.testing)

    androidTestImplementation(libs.androidx.test.junit)
    androidTestImplementation(libs.androidx.test.espresso)
    androidTestImplementation(platform(libs.compose.bom))
    androidTestImplementation(libs.compose.ui.test.junit4)
}

// ---------- JaCoCo ----------

jacoco { toolVersion = libs.versions.jacoco.get() }

tasks.withType<Test>().configureEach {
    extensions.configure<JacocoTaskExtension> {
        isIncludeNoLocationClasses = true // Robolectric-loaded classes
        excludes = listOf("jdk.internal.*")
    }
}

val coverageExcludes = listOf(
    "**/R.class", "**/R$*.class", "**/BuildConfig.*", "**/Manifest*.*",
    "**/*_Impl*.*", "**/*Dao_Impl*.*",          // Room generated
    "**/*ComposableSingletons*.*", "**/*\$lambda$*.*",
    "**/ui/theme/**",
)
val debugClasses = fileTree(layout.buildDirectory.dir("intermediates/built_in_kotlinc/debug/compileDebugKotlin/classes")) {
    exclude(coverageExcludes)
}
val debugExec = fileTree(layout.buildDirectory) { include("jacoco/testDebugUnitTest.exec") }

val jacocoTestReport by tasks.registering(JacocoReport::class) {
    group = "verification"
    description = "JaCoCo XML/HTML report for debug unit tests."
    dependsOn("testDebugUnitTest")
    classDirectories.setFrom(debugClasses)
    sourceDirectories.setFrom("src/main/java")
    executionData.setFrom(debugExec)
    reports {
        xml.required = true
        html.required = true
    }
}

// Sonar cannot enforce per-package coverage (plan C7), so CI fails here instead.
data class Layer(val name: String, val includes: List<String>, val minimum: String)
val layers = listOf(
    Layer("domain", listOf("com/foodrec/assistant/domain/**"), "0.95"),
    Layer("data", listOf("com/foodrec/assistant/data/**"), "0.85"),
    Layer("viewmodel", listOf("com/foodrec/assistant/feature/**/*ViewModel*"), "0.80"),
)
val enforcedLayers = providers.gradleProperty("coverage.enforcedLayers").getOrElse("")
    .split(',').map(String::trim).filter(String::isNotEmpty).toSet()
require(enforcedLayers.all { name -> layers.any { it.name == name } }) {
    "Unknown layer in coverage.enforcedLayers: $enforcedLayers"
}

val layerTasks = layers.filter { it.name in enforcedLayers }.map { layer ->
    tasks.register<JacocoCoverageVerification>("jacoco${layer.name.replaceFirstChar(Char::uppercase)}CoverageVerification") {
        group = "verification"
        dependsOn("testDebugUnitTest")
        classDirectories.setFrom(debugClasses.matching { include(layer.includes) })
        executionData.setFrom(debugExec)
        violationRules {
            rule {
                limit {
                    counter = "LINE"
                    minimum = layer.minimum.toBigDecimal()
                }
            }
        }
    }
}

tasks.register("jacocoLayerCoverageVerification") {
    group = "verification"
    description = "Fails if an enforced layer (coverage.enforcedLayers) is below its minimum."
    dependsOn(layerTasks)
}

tasks.named("check") { dependsOn("jacocoLayerCoverageVerification") }
