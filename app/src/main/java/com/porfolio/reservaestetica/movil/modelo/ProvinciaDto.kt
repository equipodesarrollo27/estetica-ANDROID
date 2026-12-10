package com.porfolio.reservaestetica.movil.modelo

import kotlinx.serialization.Serializable

// Recibir una provincia para elegir la ubicación (RF-34); igual al ProvinciaDto del back
@Serializable
data class ProvinciaDto(
    // Identificador de la provincia
    val id: Long,
    // Nombre de la provincia
    val nombre: String
)
