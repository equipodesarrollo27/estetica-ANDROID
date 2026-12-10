package com.porfolio.reservaestetica.movil.datos.repositorio

import com.porfolio.reservaestetica.movil.datos.remoto.UbicacionApi
import com.porfolio.reservaestetica.movil.modelo.LocalidadDto
import com.porfolio.reservaestetica.movil.modelo.PaisDto
import com.porfolio.reservaestetica.movil.modelo.ProvinciaDto
import com.porfolio.reservaestetica.movil.modelo.UbicacionDto

// Obtener países, provincias y localidades desde el back (RF-34)
class UbicacionRepositorio(
    // Llamadas de ubicación al back
    private val ubicacionApi: UbicacionApi
) {

    // Listar los países
    suspend fun listarPaises(): Resultado<List<PaisDto>> =
        ejecutarLlamada { ubicacionApi.listarPaises() }

    // Listar las provincias de un país
    suspend fun listarProvincias(paisId: Long): Resultado<List<ProvinciaDto>> =
        ejecutarLlamada { ubicacionApi.listarProvincias(paisId) }

    // Listar las localidades de una provincia
    suspend fun listarLocalidades(provinciaId: Long): Resultado<List<LocalidadDto>> =
        ejecutarLlamada { ubicacionApi.listarLocalidades(provinciaId) }

    // Obtener la provincia y la localidad del cliente (las dos en null si no tiene)
    suspend fun obtenerMiLocalidad(): Resultado<UbicacionDto> =
        ejecutarLlamada { ubicacionApi.obtenerMiLocalidad() }
}
