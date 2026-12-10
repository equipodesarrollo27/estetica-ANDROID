package com.porfolio.reservaestetica.movil.ui.pantalla

import com.porfolio.reservaestetica.movil.modelo.LocalidadDto
import com.porfolio.reservaestetica.movil.modelo.ProvinciaDto

// Guardar lo que muestra la pantalla de registro
data class RegistroEstado(
    // Email que escribió el cliente
    val email: String = "",
    // Contraseña que escribió el cliente
    val contrasena: String = "",
    // Nombre que escribió el cliente
    val nombre: String = "",
    // Apellido que escribió el cliente
    val apellido: String = "",
    // Teléfono que escribió el cliente
    val telefono: String = "",
    // Provincias del país para elegir (RF-34)
    val provincias: List<ProvinciaDto> = emptyList(),
    // Localidades de la provincia elegida
    val localidades: List<LocalidadDto> = emptyList(),
    // Provincia elegida, o null si todavía no eligió
    val provinciaSeleccionada: ProvinciaDto? = null,
    // Localidad elegida, o null si todavía no eligió
    val localidadSeleccionada: LocalidadDto? = null,
    // Texto escrito en el campo de la localidad para filtrar la lista
    val textoLocalidad: String = "",
    // Código leído del QR del centro (RFM-02)
    val codigoQr: String = "",
    // Indicar si se está esperando la respuesta del back (RNFM-16)
    val estaCargando: Boolean = false,
    // Mensaje general del error, o null si no hay error
    val mensajeError: String? = null,
    // Error de cada campo, por nombre de campo del DTO
    val erroresCampos: Map<String, String> = emptyMap()
)
