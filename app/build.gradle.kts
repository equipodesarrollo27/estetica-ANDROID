import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// Aplicar los plugins de la app: Android (con Kotlin integrado), Compose y serialización JSON
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

// Configurar la compilación de la app Android
android {
    namespace = "com.porfolio.reservaestetica.movil"
    // Compilar contra Android 17 (API 37): lo exigen Compose 1.13, Coil 3.6, core-ktx 1.19 y OkHttp 5.5
    compileSdk {
        version = release(37)
    }

    // Definir el identificador y las versiones de Android que soporta la app (RNFM-02, RNFM-18)
    defaultConfig {
        applicationId = "com.porfolio.reservaestetica.movil"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0"
    }

    // Definir la dirección del backend según la variante (RNFM-06)
    buildTypes {
        // Desarrollo: el celular por USB llega al back de la PC con "adb reverse tcp:8080 tcp:8080"
        debug {
            buildConfigField("String", "URL_BASE_API", "\"http://localhost:8080/\"")
        }
        // Producción: la URL HTTPS se define cuando se despliegue el backend
        release {
            isMinifyEnabled = false
            buildConfigField("String", "URL_BASE_API", "\"\"")
        }
    }

    // Compilar el código Java con la versión 17
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    // Habilitar Compose y la clase BuildConfig (para URL_BASE_API)
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

// Compilar el código Kotlin para Java 17
kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

// Declarar las librerías aprobadas (QM5)
dependencies {
    // Base de Android y ciclo de vida (MVVM)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)

    // Interfaz con Jetpack Compose y Material 3
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    debugImplementation(libs.androidx.ui.tooling)

    // Comunicación con la API del backend
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.kotlinx.serialization)
    implementation(libs.okhttp)
    implementation(libs.kotlinx.serialization.json)

    // Guardado local del token
    implementation(libs.androidx.datastore.preferences)

    // Cámara y lectura del código QR
    implementation(libs.androidx.camera.camera2)
    implementation(libs.androidx.camera.lifecycle)
    implementation(libs.androidx.camera.view)
    implementation(libs.mlkit.barcode.scanning)

    // Imágenes de los centros
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)

    // Pruebas unitarias
    testImplementation(libs.junit)
}
