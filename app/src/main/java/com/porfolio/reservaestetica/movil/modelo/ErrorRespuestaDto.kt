package com.porfolio.reservaestetica.movil.modelo

import kotlinx.serialization.Serializable

// Recibir el cuerpo de error que devuelve el back en todas las rutas (RNFM-13)
@Serializable
data class ErrorRespuestaDto(
    // Código HTTP del error (400, 401, 404, 409, 413)
    val estado: Int,
    // Mensaje del error para mostrar al usuario
    val mensaje: String,
    // Error de cada campo del formulario; solo viene en los errores de validación (400)
    val errores: Map<String, String>? = null
)
