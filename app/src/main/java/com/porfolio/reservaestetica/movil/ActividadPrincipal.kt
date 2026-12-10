package com.porfolio.reservaestetica.movil

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.porfolio.reservaestetica.movil.ui.componente.FondoApp
import com.porfolio.reservaestetica.movil.ui.pantalla.AccesoPantalla
import com.porfolio.reservaestetica.movil.ui.pantalla.CentroBusquedaPantalla
import com.porfolio.reservaestetica.movil.ui.pantalla.CentroListaPantalla
import com.porfolio.reservaestetica.movil.ui.pantalla.CentroPantalla
import com.porfolio.reservaestetica.movil.ui.pantalla.EscaneoQrPantalla
import com.porfolio.reservaestetica.movil.ui.pantalla.InicioSesionPantalla
import com.porfolio.reservaestetica.movil.ui.pantalla.RegistroPantalla
import com.porfolio.reservaestetica.movil.ui.pantalla.SesionViewModel
import com.porfolio.reservaestetica.movil.ui.tema.ReservaEsteticaMovilTema

// Mostrar la app con el tema de ReservaEstética y la navegación entre pantallas
class ActividadPrincipal : ComponentActivity() {

    // Crear la actividad y cargar el contenido de Compose
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Dibujar la app de borde a borde, debajo de las barras del sistema
        enableEdgeToEdge()
        // Cargar la navegación dentro del tema de la app, sobre la imagen de fondo
        setContent {
            ReservaEsteticaMovilTema {
                FondoApp {
                    NavegacionApp()
                }
            }
        }
    }
}

// Identificar las pantallas que se ven cuando no hay sesión iniciada
private enum class PantallaAcceso {
    ACCESO,
    INICIO_SESION,
    ESCANEO_QR,
    REGISTRO
}

// Decidir qué pantalla mostrar según la sesión y el paso del registro
@Composable
private fun NavegacionApp(
    // ViewModel que indica si hay una sesión iniciada
    sesionViewModel: SesionViewModel = viewModel(factory = SesionViewModel.fabrica)
) {
    // Sesión iniciada (true), sin sesión (false) o leyendo el token (null)
    val estaSesionIniciada by sesionViewModel.estado.collectAsState()
    // Pantalla visible mientras no hay sesión (se conserva al girar el celular)
    var pantallaActual by rememberSaveable { mutableStateOf(PantallaAcceso.ACCESO) }
    // Código leído del QR que se pasa al formulario de registro (vacío si se registra sin QR)
    var codigoQrLeido by rememberSaveable { mutableStateOf("") }
    // Centro cuyo detalle está abierto, o null si se ve la lista de centros
    var centroSeleccionadoId by rememberSaveable { mutableStateOf<Long?>(null) }
    // Indicar si se está en la búsqueda de centros (al cerrar el detalle se vuelve a ella y no a la lista)
    var estaBuscandoCentros by rememberSaveable { mutableStateOf(false) }

    // Dejar listas las pantallas iniciales para la próxima vez que cambie la sesión
    LaunchedEffect(estaSesionIniciada) {
        // Al entrar, preparar la pantalla de acceso para cuando se cierre o venza la sesión
        if (estaSesionIniciada == true) {
            pantallaActual = PantallaAcceso.ACCESO
            codigoQrLeido = ""
        }
        // Al salir, volver a la lista para la próxima sesión
        if (estaSesionIniciada == false) {
            centroSeleccionadoId = null
            estaBuscandoCentros = false
        }
    }

    // Mostrar la pantalla que corresponde
    when (estaSesionIniciada) {
        // Esperar mientras se lee el token guardado
        null -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        // Con sesión: detalle del centro elegido, búsqueda de centros o lista de centros del cliente
        true -> centroSeleccionadoId?.let { centroId ->
            CentroPantalla(
                centroId = centroId,
                alVolver = { centroSeleccionadoId = null }
            )
        } ?: if (estaBuscandoCentros) {
            CentroBusquedaPantalla(
                alVolver = { estaBuscandoCentros = false },
                alSeleccionarCentro = { centroId -> centroSeleccionadoId = centroId }
            )
        } else {
            CentroListaPantalla(
                alCerrarSesion = sesionViewModel::cerrarSesion,
                alSeleccionarCentro = { centroId -> centroSeleccionadoId = centroId },
                alBuscarCentros = { estaBuscandoCentros = true }
            )
        }
        // Sin sesión: acceso, inicio de sesión, escaneo del QR o registro
        false -> when (pantallaActual) {
            PantallaAcceso.ACCESO -> AccesoPantalla(
                alPulsarAcceder = { pantallaActual = PantallaAcceso.INICIO_SESION },
                alPulsarRegistrarse = {
                    codigoQrLeido = ""
                    pantallaActual = PantallaAcceso.REGISTRO
                },
                alPulsarCargarQr = { pantallaActual = PantallaAcceso.ESCANEO_QR }
            )
            PantallaAcceso.INICIO_SESION -> InicioSesionPantalla(
                alVolver = { pantallaActual = PantallaAcceso.ACCESO }
            )
            PantallaAcceso.ESCANEO_QR -> EscaneoQrPantalla(
                alLeerCodigo = { codigo ->
                    codigoQrLeido = codigo
                    pantallaActual = PantallaAcceso.REGISTRO
                },
                alVolver = { pantallaActual = PantallaAcceso.ACCESO }
            )
            PantallaAcceso.REGISTRO -> RegistroPantalla(
                codigoQr = codigoQrLeido,
                alVolver = { pantallaActual = PantallaAcceso.ACCESO }
            )
        }
    }
}
