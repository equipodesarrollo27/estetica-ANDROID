package com.porfolio.reservaestetica.movil.modelo

import kotlinx.serialization.Serializable

// Enviar los datos con los que un cliente se registra (RFM-01, RFM-02); igual al RegistroDto del back
@Serializable
data class RegistroDto(
    // Correo con el que el cliente iniciará sesión (hasta 150 caracteres)
    val email: String,
    // Contraseña en texto plano; el back la guarda cifrada
    val contrasena: String,
    // Nombre del cliente (hasta 80 caracteres)
    val nombre: String,
    // Apellido del cliente (hasta 80 caracteres)
    val apellido: String,
    // Teléfono para los recordatorios por WhatsApp (hasta 30 caracteres)
    val telefono: String,
    // Localidad elegida (RF-34); si falta, el back responde el error en el campo "localidadId"
    val localidadId: Long?,
    // Texto leído del QR del centro; asocia al cliente con ese centro como principal
    val codigoQr: String? = null
)
