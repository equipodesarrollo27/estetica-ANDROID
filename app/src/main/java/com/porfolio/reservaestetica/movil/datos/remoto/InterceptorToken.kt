package com.porfolio.reservaestetica.movil.datos.remoto

import com.porfolio.reservaestetica.movil.datos.local.SesionAlmacen
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

// Agregar el token a cada petición y cerrar la sesión si el back lo rechaza (RFM-05)
class InterceptorToken(
    // Almacén de donde se lee y se borra el token guardado
    private val sesionAlmacen: SesionAlmacen
) : Interceptor {

    // Enviar la petición con el encabezado Authorization y revisar si la respuesta es 401
    override fun intercept(cadena: Interceptor.Chain): Response {
        // Token guardado, o null si no hay sesión iniciada
        val token = runBlocking { sesionAlmacen.obtenerToken().first() }
        // Petición original, con el encabezado del token si hay sesión
        val peticion = if (token != null) {
            cadena.request().newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        } else {
            cadena.request()
        }
        // Respuesta del back a la petición
        val respuesta = cadena.proceed(peticion)
        // Borrar el token vencido o inválido para que la app vuelva al inicio de sesión
        if (token != null && respuesta.code == 401) {
            runBlocking { sesionAlmacen.borrarToken() }
        }
        return respuesta
    }
}
