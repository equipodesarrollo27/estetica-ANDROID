package com.porfolio.reservaestetica.movil.datos.remoto

import com.porfolio.reservaestetica.movil.modelo.InicioSesionDto
import com.porfolio.reservaestetica.movil.modelo.RegistroDto
import com.porfolio.reservaestetica.movil.modelo.TokenDto
import retrofit2.http.Body
import retrofit2.http.POST

// Declarar las llamadas públicas de autenticación del back (/api/autenticacion/**)
interface AutenticacionApi {

    // Registrar un cliente nuevo y recibir su token (RFM-01, RFM-02)
    @POST("api/autenticacion/registro")
    suspend fun registrar(@Body registroDto: RegistroDto): TokenDto

    // Iniciar sesión con email y contraseña y recibir el token (RFM-03)
    @POST("api/autenticacion/inicio-sesion")
    suspend fun iniciarSesion(@Body inicioSesionDto: InicioSesionDto): TokenDto
}
