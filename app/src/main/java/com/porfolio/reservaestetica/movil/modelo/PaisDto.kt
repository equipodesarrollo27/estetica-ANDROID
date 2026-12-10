package com.porfolio.reservaestetica.movil.modelo

import kotlinx.serialization.Serializable

// Recibir un país para elegir la ubicación (RF-34); igual al PaisDto del back
@Serializable
data class PaisDto(
    // Identificador del país
    val id: Long,
    // Nombre del país
    val nombre: String
)
