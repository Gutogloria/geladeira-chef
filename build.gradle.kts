// Kotlin vem embutido no Android Gradle Plugin 9. Declarar aqui o plugin do compilador
// do Compose alinha o Kotlin Gradle Plugin à versão "kotlin" do catálogo.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.hilt) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.kotlin.serialization) apply false
}
