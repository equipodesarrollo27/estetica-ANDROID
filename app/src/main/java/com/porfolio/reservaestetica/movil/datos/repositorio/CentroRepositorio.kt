package com.porfolio.reservaestetica.movil.datos.repositorio

import com.porfolio.reservaestetica.movil.datos.remoto.CentroApi
import com.porfolio.reservaestetica.movil.modelo.CentroDto

// Obtener los centros del cliente desde el back
class CentroRepositorio(
    // Llamadas de centros al back
    private val centroApi: CentroApi
) {

    // Listar los centros del cliente, con el principal primero (RFM-10)
    suspend fun listar(): Resultado<List<CentroDto>> =
        ejecutarLlamada { centroApi.listar() }

    // Obtener un centro activo, esté o no asociado; el back responde 404 si no existe o está suspendido (RFM-11)
    suspend fun obtener(id: Long): Resultado<CentroDto> =
        ejecutarLlamada { centroApi.obtener(id) }

    // Buscar los centros activos de una localidad, con la categoría como filtro opcional (RFM-14)
    suspend fun buscar(localidadId: Long, categoria: String?): Resultado<List<CentroDto>> =
        ejecutarLlamada { centroApi.buscar(localidadId, categoria) }

    // Agregar un centro a los centros del cliente (RF-22d)
    suspend fun asociar(id: Long): Resultado<CentroDto> =
        ejecutarLlamada { centroApi.asociar(id) }
}
