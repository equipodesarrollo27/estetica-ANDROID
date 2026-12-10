package com.porfolio.reservaestetica.movil.modelo

import kotlinx.serialization.Serializable

// Recibir una imagen de la galería del centro; igual al EstablecimientoImagenDto del back
@Serializable
data class EstablecimientoImagenDto(
    // Identificador de la imagen
    val id: Long,
    // Ruta de la imagen dentro de /imagenes/**
    val url: String,
    // Posición de la imagen en la galería (1 a 10)
    val orden: Int
)
