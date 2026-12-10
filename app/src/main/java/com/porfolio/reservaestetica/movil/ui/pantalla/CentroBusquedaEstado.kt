package com.porfolio.reservaestetica.movil.ui.pantalla

import com.porfolio.reservaestetica.movil.modelo.CentroDto
import com.porfolio.reservaestetica.movil.modelo.LocalidadDto
import com.porfolio.reservaestetica.movil.modelo.ProvinciaDto

// Guardar lo que muestra la búsqueda de centros (RFM-14)
data class CentroBusquedaEstado(
    // Provincias del país para elegir
    val provincias: List<ProvinciaDto> = emptyList(),
    // Localidades de la provincia elegida
    val localidades: List<LocalidadDto> = emptyList(),
    // Provincia elegida, o null si todavía no eligió
    val provinciaSeleccionada: ProvinciaDto? = null,
    // Localidad elegida, o null si todavía no eligió
    val localidadSeleccionada: LocalidadDto? = null,
    // Texto escrito en el campo de la localidad para filtrar la lista
    val textoLocalidad: String = "",
    // Categoría elegida (DAMAS, CABALLEROS o UNISEX), o null para todas
    val categoriaSeleccionada: String? = null,
    // Centros encontrados en la última búsqueda
    val centros: List<CentroDto> = emptyList(),
    // Indicar si se está esperando la respuesta del back (RNFM-16)
    val estaCargando: Boolean = false,
    // Mensaje del error, o null si no hay error
    val mensajeError: String? = null,
    // Indicar si ya se buscó al menos una vez (para distinguir "sin resultados" de "elegí una localidad")
    val haBuscado: Boolean = false
)
