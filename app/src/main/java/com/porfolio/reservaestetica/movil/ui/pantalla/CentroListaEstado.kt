package com.porfolio.reservaestetica.movil.ui.pantalla

import com.porfolio.reservaestetica.movil.modelo.CentroDto

// Guardar lo que muestra la lista de centros
data class CentroListaEstado(
    // Centros del cliente, con el principal primero
    val centros: List<CentroDto> = emptyList(),
    // Indicar si se está esperando la respuesta del back (RNFM-16)
    val estaCargando: Boolean = true,
    // Mensaje del error, o null si no hay error
    val mensajeError: String? = null
)
