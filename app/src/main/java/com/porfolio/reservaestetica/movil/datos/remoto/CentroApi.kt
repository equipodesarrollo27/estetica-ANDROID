package com.porfolio.reservaestetica.movil.datos.remoto

import com.porfolio.reservaestetica.movil.modelo.CentroDto
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

// Declarar las llamadas de centros del back (/api/centros/**, rol CLIENTE)
interface CentroApi {

    // Listar los centros del cliente, con el principal primero (RFM-10)
    @GET("api/centros")
    suspend fun listar(): List<CentroDto>

    // Obtener un centro activo con imágenes, servicios y horarios, esté o no asociado (RFM-11, RFM-14)
    @GET("api/centros/{id}")
    suspend fun obtener(@Path("id") id: Long): CentroDto

    // Buscar los centros activos de una localidad; sin categoría trae todas (RFM-14)
    @GET("api/centros/busqueda")
    suspend fun buscar(@Query("localidadId") localidadId: Long, @Query("categoria") categoria: String?): List<CentroDto>

    // Agregar un centro a los centros del cliente; el primero queda como principal (RF-22d)
    @POST("api/centros/{id}/asociacion")
    suspend fun asociar(@Path("id") id: Long): CentroDto
}
