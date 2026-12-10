package com.porfolio.reservaestetica.movil.modelo

import kotlinx.serialization.Serializable
import java.math.BigDecimal

// Recibir un servicio que ofrece el centro; igual al ServicioDto del back
@Serializable
data class ServicioDto(
    // Identificador del servicio
    val id: Long,
    // Nombre del servicio (hasta 120 caracteres)
    val nombre: String,
    // Precio en pesos argentinos, sin pasar por Double (RNFM-11)
    @Serializable(with = BigDecimalSerializador::class)
    val precio: BigDecimal,
    // Duración del servicio en minutos
    val duracionMinutos: Int,
    // Indicar si el servicio está disponible para reservar
    val activo: Boolean
)
