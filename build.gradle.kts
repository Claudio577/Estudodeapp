// Arquivo: build.gradle.kts (Project level)

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    // 🔹 Adicione o plugin do Google Services
    id("com.google.gms.google-services") version "4.4.2" apply false
}
