plugins {
    alias(libs.plugins.android.application)
    // ELIMINADO: Se quitó id("org.jetbrains.kotlin.android") para evitar la duplicación
    alias(libs.plugins.kotlin.compose)
}


android {
    namespace = "com.example.proyectoeva2"
    compileSdk = 35 // Cambiado a un SDK estable (35) para evitar errores experimentales con el compilador de Compose

    defaultConfig {
        applicationId = "com.example.proyectoeva2"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    // El bloque "kotlin" al final del archivo configurará la compatibilidad con las opciones del compilador moderno
    buildFeatures {
        compose = true
        viewBinding = true // Activado para que resuelvas tus clases de ViewBinding anteriores
    }
}

dependencies {
    // BOM de Compose
    implementation(platform(libs.androidx.compose.bom))

    // Core de Compose y Material 3
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)

    // Navegación Segura en Jetpack Compose
    implementation("androidx.navigation:navigation-compose:2.8.5")

    // Iconos extendidos para botones de edición y retroceso
    implementation("androidx.compose.material:material-icons-extended")

    // Testing y depuración
    implementation("androidx.appcompat:appcompat:1.7.0")
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)

    // conecta la API REST de MySQL
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")

    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
}
