// Declarar los plugins del proyecto sin aplicarlos (cada módulo aplica los que usa)
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
}
