package com.porfolio.reservaestetica.movil.modelo

import kotlinx.serialization.Serializable

// Recibir una localidad para elegir la ubicación (RF-34); igual al LocalidadDto del back
@Serializable
data class LocalidadDto(
    // Identificador de la localidad
    val id: Long,
    // Nombre de la localidad, ciudad o barrio (CABA)
    val nombre: String,
    // Partido o departamento; distingue localidades con el mismo nombre
    val departamento: String
)
