import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    id("kotlin-parcelize")
}

// Lee la URL del backend desde local.properties (ese archivo no se sube a git).
// Si no existe, usa la dirección del PC vista desde el emulador de Android Studio.
val localProperties = Properties().apply {
    val archivo = rootProject.file("local.properties")
    if (archivo.exists()) archivo.inputStream().use { load(it) }
}
/** Retrofit exige que la URL base termine en "/". */
fun conBarraFinal(url: String): String = url.trim().let { if (it.endsWith("/")) it else "$it/" }

// Debug: el backend local (pulseup.baseUrl, puede ser http con la IP del PC).
val baseUrlDebug: String = conBarraFinal(localProperties.getProperty("pulseup.baseUrl", "http://192.168.0.187:5050"))

// Release: el backend en producción (pulseup.baseUrl.release); si falta, el servidor de PythonAnywhere.
val baseUrlRelease: String =
    conBarraFinal(localProperties.getProperty("pulseup.baseUrl.release", "https://santiago98.pythonanywhere.com"))

// Versión que ven los usuarios y nombre del APK final (PulseUp-v1.0.0.apk).
val versionApp = "1.0.1"

// Firma del release: keystore.properties en la raíz (no se sube a git).
// Debe tener storeFile, storePassword, keyAlias y keyPassword.
val archivoKeystore = rootProject.file("keystore.properties")
val keystoreProperties = Properties().apply {
    if (archivoKeystore.exists()) archivoKeystore.inputStream().use { load(it) }
}
val clavesKeystore = listOf("storeFile", "storePassword", "keyAlias", "keyPassword")
val faltanEnKeystore: List<String> = clavesKeystore.filter { keystoreProperties.getProperty(it).isNullOrBlank() }

/** null = se puede firmar; si no, el motivo para detener el build de release. */
val problemaFirma: String? = when {
    !archivoKeystore.exists() ->
        "Falta keystore.properties en la raíz del proyecto. Créalo con storeFile, storePassword, keyAlias y keyPassword " +
            "(ver la sección 'Generar el APK' del README). El build de debug no lo necesita."
    faltanEnKeystore.isNotEmpty() ->
        "A keystore.properties le faltan: ${faltanEnKeystore.joinToString()}."
    !rootProject.file(keystoreProperties.getProperty("storeFile")).exists() ->
        "No se encuentra el keystore indicado en storeFile: ${keystoreProperties.getProperty("storeFile")}."
    !baseUrlRelease.startsWith("https://") ->
        "La URL del release debe usar https (pulseup.baseUrl.release = $baseUrlRelease)."
    else -> null
}

android {
    namespace = "com.example.pulseup" //Cambiar Package de inicio al momento de crear proyecto
    compileSdk = 37
    defaultConfig {
        applicationId = "com.example.pulseup" //Cambiar Package de inicio al momento de crear proyecto
        minSdk = 24
        targetSdk = 37
        versionCode = 2
        versionName = versionApp
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        if (problemaFirma == null) {
            create("release") {
                storeFile = rootProject.file(keystoreProperties.getProperty("storeFile"))
                storePassword = keystoreProperties.getProperty("storePassword")
                keyAlias = keystoreProperties.getProperty("keyAlias")
                keyPassword = keystoreProperties.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        debug {
            buildConfigField("String", "BASE_URL", "\"$baseUrlDebug\"")
            // Debug puede hablar por http con el backend local (IP del PC).
            manifestPlaceholders["usaTraficoEnClaro"] = "true"
        }
        release {
            buildConfigField("String", "BASE_URL", "\"$baseUrlRelease\"")
            // Release solo usa https.
            manifestPlaceholders["usaTraficoEnClaro"] = "false"
            signingConfig = signingConfigs.findByName("release")
            // Sin minificar para no arriesgar fallos con Retrofit y Gson antes de la entrega.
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
        // Permite usar java.time (LocalDate, YearMonth) con minSdk 24
        isCoreLibraryDesugaringEnabled = true
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_11)
    }
}

// Sin firma válida, el empaquetado del release se detiene con un mensaje claro (debug no se ve afectado).
val motivoSinFirma: String? = problemaFirma
tasks.matching { it.name == "packageRelease" || it.name == "bundleRelease" }.configureEach {
    val motivo = motivoSinFirma
    doFirst { if (motivo != null) throw GradleException(motivo) }
}

// Copia el APK firmado como app/build/outputs/pulseup/PulseUp-v<versión>.apk al terminar assembleRelease.
val nombreApk = "PulseUp-v$versionApp.apk"
androidComponents {
    onVariants(selector().withBuildType("release")) { variant ->
        val apk = variant.artifacts.get(com.android.build.api.artifact.SingleArtifact.APK)
        val nombre = nombreApk // copia local: el configuration cache no admite referencias al script
        val copiar = tasks.register<Copy>("copiarApkRelease") {
            from(apk) {
                include("*.apk")
                rename { nombre }
            }
            into(layout.buildDirectory.dir("outputs/pulseup"))
        }
        tasks.matching { it.name == "assembleRelease" }.configureEach { finalizedBy(copiar) }
    }
}


dependencies {
    // Compose BOM
    implementation(platform(libs.androidx.compose.bom))
    // Core Android
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    // Compose UI
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    // Íconos extendidos (incluye la llama del calendario); la versión la pone el BOM
    implementation("androidx.compose.material:material-icons-extended")
    // Navigation Compose
    implementation("androidx.navigation:navigation-compose:2.7.6")
    // ViewModel Compose
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.7.0")
    // Retrofit para API
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.11.0")
    // Coil: carga de las fotos de los ejercicios
    implementation(libs.coil.compose)
    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
    // DataStore para preferencias (reemplazo de SharedPreferences)
    implementation("androidx.datastore:datastore-preferences:1.0.0")
    implementation(libs.androidx.espresso.core)
    // Desugaring: soporte de java.time en Android 7 (API 24) y similares
    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.1.5")
    // Testing
    testImplementation(libs.junit)
    // Pruebas de ViewModels: reemplaza Dispatchers.Main y controla el tiempo virtual
    testImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}