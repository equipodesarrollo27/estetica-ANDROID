package com.porfolio.reservaestetica.movil.datos.remoto

import com.porfolio.reservaestetica.movil.BuildConfig
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

// Armar la conexión con la API del back (Retrofit + OkHttp + kotlinx.serialization)
object ConexionApi {

    // Leer el JSON del back ignorando los campos que la app todavía no usa
    val formatoJson = Json { ignoreUnknownKeys = true }

    // Crear Retrofit con la URL base de la variante y el interceptor que agrega el token
    fun crearRetrofit(interceptorToken: InterceptorToken): Retrofit {
        // Cliente HTTP que pasa cada petición por el interceptor del token
        val clienteHttp = OkHttpClient.Builder()
            .addInterceptor(interceptorToken)
            .build()
        return Retrofit.Builder()
            .baseUrl(BuildConfig.URL_BASE_API)
            .client(clienteHttp)
            .addConverterFactory(formatoJson.asConverterFactory("application/json".toMediaType()))
            .build()
    }
}
