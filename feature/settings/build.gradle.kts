// Settings, and the Licences screen it opens.
plugins {
    alias(libs.plugins.tokkl.android.feature.screen)
    alias(libs.plugins.kotlin.serialization)
}

dependencies {
    implementation(project(":core:ui"))
    implementation(project(":core:platform"))
    implementation(project(":core:session"))
    implementation(project(":core:cache"))
    implementation(project(":core:catalog"))
    implementation(project(":core:navigation"))
    // The chime note asks for the notification permission.
    implementation(libs.androidx.activity.compose)

    // PomodoroDefaultsUiTest draws edge to edge through androidx.core's WindowCompat, which
    // comes with activity.
    androidTestImplementation(libs.androidx.activity.compose)
}
