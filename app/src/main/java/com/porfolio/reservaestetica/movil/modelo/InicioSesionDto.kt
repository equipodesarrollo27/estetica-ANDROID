package com.porfolio.reservaestetica.movil.modelo

import kotlinx.serialization.Serializable

// Enviar el email y la contraseña para iniciar sesión (RFM-03); igual al InicioSesionDto del back
@Serializable
data class InicioSesionDto(
    // Correo con el que el usuario está registrado
    val email: String,
    // Contraseña en texto plano
    val contrasena: String
)
