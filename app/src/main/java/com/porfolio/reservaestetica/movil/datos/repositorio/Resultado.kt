package com.porfolio.reservaestetica.movil.datos.repositorio

import com.porfolio.reservaestetica.movil.datos.remoto.ConexionApi
import com.porfolio.reservaestetica.movil.modelo.ErrorRespuestaDto
import retrofit2.HttpException
import java.io.IOException

// Mensaje cuando no se puede llegar al back
private const val MENSAJE_SIN_CONEXION = "No se pudo conectar con el servidor"

// Representar la respuesta de un repositorio: el dato pedido o el error para mostrar (RNFM-13)
sealed class Resultado<out T> {

    // Llamada exitosa con el dato devuelto
    data class Exito<out T>(
        // Dato que devolvió el back
        val dato: T
    ) : Resultado<T>()

    // Llamada fallida con el mensaje general y el error de cada campo
    data class Error(
        // Mensaje para mostrar al usuario (el "mensaje" del back o uno propio de la app)
        val mensaje: String,
        // Error de cada campo del formulario, por nombre de campo
        val errores: Map<String, String> = emptyMap()
    ) : Resultado<Nothing>()
}

// Ejecutar una llamada al back y convertir los errores HTTP y de red en Resultado.Error
internal suspend fun <T> ejecutarLlamada(llamada: suspend () -> T): Resultado<T> =
    try {
        Resultado.Exito(llamada())
    } catch (excepcion: HttpException) {
        convertirError(excepcion)
    } catch (excepcion: IOException) {
        Resultado.Error(MENSAJE_SIN_CONEXION)
    }

// Leer el cuerpo de error del back y devolver su mensaje y los errores por campo
internal fun convertirError(excepcion: HttpException): Resultado.Error {
    // Texto JSON del error, si el back lo envió
    val cuerpoError = excepcion.response()?.errorBody()?.string()
    // Error del back ya leído, o null si el cuerpo no tiene el formato esperado
    val errorRespuestaDto = cuerpoError?.let { textoJson ->
        runCatching { ConexionApi.formatoJson.decodeFromString<ErrorRespuestaDto>(textoJson) }.getOrNull()
    }
    return Resultado.Error(
        mensaje = errorRespuestaDto?.mensaje ?: excepcion.message(),
        errores = errorRespuestaDto?.errores ?: emptyMap()
    )
}
