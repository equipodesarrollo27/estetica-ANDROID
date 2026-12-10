package com.porfolio.reservaestetica.movil.ui.pantalla

import com.porfolio.reservaestetica.movil.modelo.CentroDto

// Guardar lo que muestra el detalle de un centro
data class CentroEstado(
    // Centro con sus imágenes, servicios y horarios, o null mientras no llegó
    val centro: CentroDto? = null,
    // Indicar si se está esperando la respuesta del back (RNFM-16)
    val estaCargando: Boolean = true,
    // Mensaje del error, o null si no hay error
    val mensajeError: String? = null,
    // Indicar si se está esperando la respuesta al agregar el centro a "Mis centros" (RF-22d)
    val estaAsociando: Boolean = false,
    // Mensaje del error al agregar el centro, o null si no hay error
    val mensajeErrorAsociacion: String? = null
)
