package com.porfolio.reservaestetica.movil

import android.app.Application
import com.porfolio.reservaestetica.movil.datos.local.SesionAlmacen
import com.porfolio.reservaestetica.movil.datos.remoto.AutenticacionApi
import com.porfolio.reservaestetica.movil.datos.remoto.CentroApi
import com.porfolio.reservaestetica.movil.datos.remoto.ConexionApi
import com.porfolio.reservaestetica.movil.datos.remoto.InterceptorToken
import com.porfolio.reservaestetica.movil.datos.remoto.UbicacionApi
import com.porfolio.reservaestetica.movil.datos.repositorio.AutenticacionRepositorio
import com.porfolio.reservaestetica.movil.datos.repositorio.CentroRepositorio
import com.porfolio.reservaestetica.movil.datos.repositorio.UbicacionRepositorio

// Crear una sola vez el almacén, la API y los repositorios que usan los ViewModel
class AplicacionReservaEstetica : Application() {

    // Almacén del token de la sesión, compartido por toda la app
    val sesionAlmacen by lazy { SesionAlmacen(this) }

    // Conexión con el back, compartida por todas las API
    val retrofit by lazy { ConexionApi.crearRetrofit(InterceptorToken(sesionAlmacen)) }

    // Repositorio de registro, inicio y cierre de sesión
    val autenticacionRepositorio by lazy {
        AutenticacionRepositorio(
            autenticacionApi = retrofit.create(AutenticacionApi::class.java),
            sesionAlmacen = sesionAlmacen,
            mensajeSoloClientes = getString(R.string.mensaje_solo_clientes)
        )
    }

    // Repositorio de los centros del cliente
    val centroRepositorio by lazy { CentroRepositorio(retrofit.create(CentroApi::class.java)) }

    // Repositorio de países, provincias y localidades (RF-34)
    val ubicacionRepositorio by lazy { UbicacionRepositorio(retrofit.create(UbicacionApi::class.java)) }
}
