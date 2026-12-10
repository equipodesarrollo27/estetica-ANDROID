package com.porfolio.reservaestetica.movil.modelo

import kotlinx.serialization.Serializable

// Recibir un centro del cliente o encontrado en la búsqueda (RFM-10, RFM-11, RFM-14); igual al CentroDto del back
@Serializable
data class CentroDto(
    // Identificador del establecimiento
    val id: Long,
    // Nombre comercial del centro
    val nombre: String,
    // Público que atiende: DAMAS, CABALLEROS o UNISEX
    val categoria: String,
    // Calle y número del local
    val direccion: String,
    // Localidad o ciudad del local
    val localidad: String,
    // Teléfono de contacto del local
    val telefono: String,
    // Indicar si es el centro principal del cliente
    val esPrincipal: Boolean,
    // Indicar si el centro está entre los centros del cliente (si no, se puede agregar desde el detalle)
    val estaAsociado: Boolean,
    // Imágenes de la galería en orden
    val imagenes: List<EstablecimientoImagenDto> = emptyList(),
    // Servicios activos que ofrece
    val servicios: List<ServicioDto> = emptyList(),
    // Días y franjas de atención
    val horarios: List<HorarioAtencionDto> = emptyList()
)
