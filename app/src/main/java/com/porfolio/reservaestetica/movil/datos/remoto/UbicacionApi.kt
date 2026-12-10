package com.porfolio.reservaestetica.movil.datos.remoto

import com.porfolio.reservaestetica.movil.modelo.LocalidadDto
import com.porfolio.reservaestetica.movil.modelo.PaisDto
import com.porfolio.reservaestetica.movil.modelo.ProvinciaDto
import com.porfolio.reservaestetica.movil.modelo.UbicacionDto
import retrofit2.http.GET
import retrofit2.http.Path

// Declarar las llamadas de ubicación del back (/api/ubicacion/**, públicas, RF-34)
interface UbicacionApi {

    // Listar los países
    @GET("api/ubicacion/paises")
    suspend fun listarPaises(): List<PaisDto>

    // Listar las provincias de un país, ordenadas por nombre
    @GET("api/ubicacion/paises/{paisId}/provincias")
    suspend fun listarProvincias(@Path("paisId") paisId: Long): List<ProvinciaDto>

    // Listar las localidades de una provincia, ordenadas por nombre
    @GET("api/ubicacion/provincias/{provinciaId}/localidades")
    suspend fun listarLocalidades(@Path("provinciaId") provinciaId: Long): List<LocalidadDto>

    // Obtener la provincia y la localidad del cliente con sesión iniciada (exige token de CLIENTE)
    @GET("api/ubicacion/mi-localidad")
    suspend fun obtenerMiLocalidad(): UbicacionDto
}
