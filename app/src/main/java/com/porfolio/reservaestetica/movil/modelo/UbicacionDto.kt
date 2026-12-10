package com.porfolio.reservaestetica.movil.modelo

import kotlinx.serialization.Serializable

// Recibir la provincia y la localidad del cliente para precargar la búsqueda (RFM-14); igual al UbicacionDto del back.
// Las dos llegan en null si el cliente no tiene localidad cargada
@Serializable
data class UbicacionDto(
    // Provincia de la localidad del cliente
    val provincia: ProvinciaDto? = null,
    // Localidad del cliente
    val localidad: LocalidadDto? = null
)
