package com.porfolio.reservaestetica.movil.datos.repositorio

import com.porfolio.reservaestetica.movil.datos.local.SesionAlmacen
import com.porfolio.reservaestetica.movil.datos.remoto.AutenticacionApi
import com.porfolio.reservaestetica.movil.modelo.InicioSesionDto
import com.porfolio.reservaestetica.movil.modelo.RegistroDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Rol que deben tener los usuarios de la app (RFM-04)
private const val ROL_CLIENTE = "CLIENTE"

// Registrar, iniciar y cerrar la sesión del cliente, uniendo la API y el token guardado
class AutenticacionRepositorio(
    // Llamadas de autenticación al back
    private val autenticacionApi: AutenticacionApi,
    // Almacén donde se guarda el token
    private val sesionAlmacen: SesionAlmacen,
    // Mensaje para los usuarios que no tienen rol CLIENTE (sale de strings.xml)
    private val mensajeSoloClientes: String
) {

    // Avisar si hay un token guardado, es decir, si la sesión está iniciada
    fun estaSesionIniciada(): Flow<Boolean> =
        sesionAlmacen.obtenerToken().map { token -> token != null }

    // Registrar al cliente con el código del QR y guardar su token (RFM-01, RFM-02)
    suspend fun registrar(registroDto: RegistroDto): Resultado<Unit> {
        // Respuesta del back al registro
        val resultado = ejecutarLlamada { autenticacionApi.registrar(registroDto) }
        // Guardar el token solo si el usuario es cliente
        return when (resultado) {
            is Resultado.Exito -> if (resultado.dato.rol == ROL_CLIENTE) {
                sesionAlmacen.guardarToken(resultado.dato.token)
                Resultado.Exito(Unit)
            } else {
                Resultado.Error(mensajeSoloClientes)
            }
            is Resultado.Error -> resultado
        }
    }

    // Iniciar sesión y guardar el token; rechazar a quien no sea cliente (RFM-03, RFM-04)
    suspend fun iniciarSesion(inicioSesionDto: InicioSesionDto): Resultado<Unit> {
        // Respuesta del back al inicio de sesión
        val resultado = ejecutarLlamada { autenticacionApi.iniciarSesion(inicioSesionDto) }
        // Guardar el token solo si el usuario es cliente
        return when (resultado) {
            is Resultado.Exito -> if (resultado.dato.rol == ROL_CLIENTE) {
                sesionAlmacen.guardarToken(resultado.dato.token)
                Resultado.Exito(Unit)
            } else {
                Resultado.Error(mensajeSoloClientes)
            }
            is Resultado.Error -> resultado
        }
    }

    // Cerrar la sesión borrando el token guardado (RFM-06)
    suspend fun cerrarSesion() {
        sesionAlmacen.borrarToken()
    }
}
