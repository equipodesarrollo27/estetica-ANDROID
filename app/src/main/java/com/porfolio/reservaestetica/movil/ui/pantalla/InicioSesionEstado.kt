package com.porfolio.reservaestetica.movil.ui.pantalla

// Guardar lo que muestra la pantalla de inicio de sesión
data class InicioSesionEstado(
    // Email que escribió el usuario
    val email: String = "",
    // Contraseña que escribió el usuario
    val contrasena: String = "",
    // Indicar si se está esperando la respuesta del back (RNFM-16)
    val estaCargando: Boolean = false,
    // Mensaje general del error, o null si no hay error
    val mensajeError: String? = null,
    // Error de cada campo, por nombre de campo del DTO
    val erroresCampos: Map<String, String> = emptyMap()
)
