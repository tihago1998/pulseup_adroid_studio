package com.example.pulseup.data

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import com.example.pulseup.BuildConfig
import com.example.pulseup.data.remote.EntrenamientoApi
import com.example.pulseup.data.remote.PerfilFisicoApi
import com.example.pulseup.data.remote.PlanApi

object RetrofitClient {

    // La URL del backend la pone Gradle: debug lee pulseup.baseUrl y release pulseup.baseUrl.release
    // (o el servidor de producción). Siempre termina en "/".
    private const val BASE_URL = BuildConfig.BASE_URL

    /** URL del backend; los repositorios la usan para completar las rutas de las fotos. */
    val baseUrl: String get() = BASE_URL

    // El detalle de cada petición (con token y contraseñas) solo se escribe en el log en debug.
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY else HttpLoggingInterceptor.Level.NONE
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(30, TimeUnit.SECONDS) // 30 segundos
        .readTimeout(30, TimeUnit.SECONDS)    // 30 segundos
        .build()

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    // Usuarios y perfil
    val api: ApiService by lazy { retrofit.create(ApiService::class.java) }

    // Ejercicios y rutinas
    val entrenamientoApi: EntrenamientoApi by lazy { retrofit.create(EntrenamientoApi::class.java) }

    // Plan semanal y calendario
    val planApi: PlanApi by lazy { retrofit.create(PlanApi::class.java) }

    // Perfil físico (fecha de nacimiento, peso, estatura, nivel)
    val perfilFisicoApi: PerfilFisicoApi by lazy { retrofit.create(PerfilFisicoApi::class.java) }
}
