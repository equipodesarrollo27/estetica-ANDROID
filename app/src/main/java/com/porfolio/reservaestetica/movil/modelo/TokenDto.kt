package com.porfolio.reservaestetica.movil.modelo

import kotlinx.serialization.Serializable

// Recibir el token JWT y el rol al registrarse o iniciar sesión; igual al TokenDto del back
@Serializable
data class TokenDto(
    // Token que se envía en el encabezado Authorization: Bearer <token>
    val token: String,
    // Rol del usuario: CLIENTE, ADMIN_ESTABLECIMIENTO o ADMIN_PLATAFORMA
    val rol: String
)
