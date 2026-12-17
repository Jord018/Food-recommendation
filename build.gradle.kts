plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.sonarqube)
}

sonar {
    properties {
        property("sonar.projectKey", providers.environmentVariable("SONAR_PROJECT_KEY").getOrElse("food-recommendation-assistant"))
        providers.environmentVariable("SONAR_ORGANIZATION").orNull?.let { property("sonar.organization", it) }
        property("sonar.host.url", providers.environmentVariable("SONAR_HOST_URL").getOrElse("https://sonarcloud.io"))
        // Inherited by :app, resolved relative to the module dir.
        property("sonar.coverage.jacoco.xmlReportPaths", "build/reports/jacoco/jacocoTestReport/jacocoTestReport.xml")
        property("sonar.androidLint.reportPaths", "build/reports/lint-results-debug.xml")
        property("sonar.exclusions", "**/build/generated/**")
        property("sonar.coverage.exclusions", "**/ui/theme/**,**/*Activity.kt,**/FoodRecApp.kt,**/AppContainer.kt")
    }
}
